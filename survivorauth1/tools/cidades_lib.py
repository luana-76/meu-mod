#!/usr/bin/env python3
"""
Biblioteca para gerar estruturas (.nbt) estilo DayZ para o mod Zumbi Survival.
Minecraft 1.21.x - formato de structure template (DataVersion 3955 = 1.21.1).

Convencao: em cada "Part" (peca), y=0 e a camada do chao (superficie).
Paredes comecam em y=1. Nas pecas finais, a camada de superficie fica em y=F
(F camadas de fundacao por baixo).
"""
import random
import nbtlib
from nbtlib import Compound, List, Int, String, Double, Byte

DATA_VERSION = 3955
F = 6          # camadas de fundacao abaixo da superficie
CARVE = 15     # altura (acima da superficie) que e limpa com ar

CW = {'north': 'east', 'east': 'south', 'south': 'west', 'west': 'north'}
DIRV = {'north': (0, -1), 'south': (0, 1), 'west': (-1, 0), 'east': (1, 0)}
COLORS = ['red', 'blue', 'white', 'black', 'gray', 'yellow', 'green', 'orange',
          'light_blue', 'brown', 'light_gray', 'cyan']


def B(name, **p):
    if ':' not in name:
        name = 'minecraft:' + name
    props = tuple(sorted((k, (str(v).lower() if isinstance(v, bool) else str(v))) for k, v in p.items()))
    return (name, props)


AIR = B('air')


def bname(blk):
    return blk[0].split(':', 1)[1]


def rot_block(blk, rot):
    """Gira o estado do bloco 90 graus no sentido horario 'rot' vezes."""
    rot %= 4
    if rot == 0:
        return blk
    name, props = blk
    d = dict(props)
    if 'facing' in d and d['facing'] in CW:
        v = d['facing']
        for _ in range(rot):
            v = CW[v]
        d['facing'] = v
    if 'axis' in d and d['axis'] in ('x', 'z') and rot % 2 == 1:
        d['axis'] = 'z' if d['axis'] == 'x' else 'x'
    return (name, tuple(sorted(d.items())))


class Part:
    def __init__(self, w, h, d):
        self.w, self.h, self.d = w, h, d
        self.b = {}
        self.n = {}
        self.ents = []   # (x, y, z, nbt)

    def set(self, x, y, z, blk, nbt=None):
        if 0 <= x < self.w and 0 <= y < self.h and 0 <= z < self.d:
            self.b[(x, y, z)] = blk
            if nbt is not None:
                self.n[(x, y, z)] = nbt
            else:
                self.n.pop((x, y, z), None)

    def get(self, x, y, z):
        return self.b.get((x, y, z))

    def fill(self, x1, y1, z1, x2, y2, z2, blk):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    self.set(x, y, z, blk)

    def ring(self, x1, z1, x2, z2, y1, y2, blk):
        """Perimetro (parede) de um retangulo."""
        for y in range(y1, y2 + 1):
            for x in range(x1, x2 + 1):
                self.set(x, y, z1, blk)
                self.set(x, y, z2, blk)
            for z in range(z1, z2 + 1):
                self.set(x1, y, z, blk)
                self.set(x2, y, z, blk)

    def paste(self, src, ox, oy, oz, rot=0, skip_air=True):
        rot %= 4
        for (x, y, z), blk in src.b.items():
            if skip_air and blk == AIR:
                continue
            nx, nz, cw, cd = x, z, src.w, src.d
            for _ in range(rot):
                nx, nz = cd - 1 - nz, nx
                cw, cd = cd, cw
            self.set(ox + nx, oy + y, oz + nz, rot_block(blk, rot), src.n.get((x, y, z)))
        for (x, y, z, nbt) in src.ents:
            nx, nz, cw, cd = x, z, src.w, src.d
            for _ in range(rot):
                nx, nz = cd - 1 - nz, nx
                cw, cd = cd, cw
            self.ents.append((ox + nx, oy + y, oz + nz, nbt))


def rot_dims(w, d, rot):
    return (d, w) if rot % 2 else (w, d)


FACE_FOR_ROT = {'south': 0, 'west': 1, 'north': 2, 'east': 3}  # porta (sul local) -> direcao


# ------------------------------------------------------------------ itens
def chest(P, x, y, z, facing, loot):
    P.set(x, y, z, B('chest', facing=facing),
          Compound({'id': String('minecraft:chest'), 'LootTable': String('zs:chests/' + loot)}))


def barrel(P, x, y, z, loot=None, facing='up'):
    nbt = None
    if loot:
        nbt = Compound({'id': String('minecraft:barrel'), 'LootTable': String('zs:chests/' + loot)})
    P.set(x, y, z, B('barrel', facing=facing), nbt)


def bed(P, x, y, z, facing, color='red'):
    """(x,z) = pe da cama; a cabeceira fica na direcao 'facing'."""
    dx, dz = DIRV[facing]
    P.set(x, y, z, B(color + '_bed', facing=facing, part='foot'))
    P.set(x + dx, y, z + dz, B(color + '_bed', facing=facing, part='head'))


def door(P, x, z, facing, kind='oak', opened=False, hinge='left', y=1):
    P.set(x, y, z, B(kind + '_door', facing=facing, half='lower', hinge=hinge, open=opened))
    P.set(x, y + 1, z, B(kind + '_door', facing=facing, half='upper', hinge=hinge, open=opened))


def table(P, x, y, z, plate='spruce_pressure_plate', fence='spruce_fence'):
    P.set(x, y, z, B(fence))
    P.set(x, y + 1, z, B(plate))


def zombie_nbt(rng=None):
    return Compound({'id': String('minecraft:zombie'), 'PersistenceRequired': Byte(1)})


# ------------------------------------------------------------------ veiculos
def vehicle(rng, kind='car', color=None):
    """Veiculo abandonado. Comprimento ao longo de X, largura 3 (Z). y=0 e o chao
    (as rodas ficam em y=0, entao cole o veiculo em y=1 do chao)."""
    c = color or rng.choice(COLORS)
    body = B(c + '_concrete')
    wheel = B('black_concrete')
    glass = B('tinted_glass')
    if kind == 'car':
        L = 5
        P = Part(L, 5, 3)
        for x in (0, 4):
            for z in (0, 2):
                P.set(x, 0, z, wheel)
        P.fill(0, 1, 0, 4, 1, 2, body)
        P.fill(1, 2, 0, 3, 2, 2, glass)
        P.set(2, 2, 1, AIR)
        P.fill(1, 3, 0, 3, 3, 2, body)
        # farol / lanterna
        P.set(4, 1, 0, B('yellow_concrete'))
        P.set(4, 1, 2, B('yellow_concrete'))
        P.set(0, 1, 0, B('red_concrete'))
        P.set(0, 1, 2, B('red_concrete'))
    else:  # caminhao
        L = 9
        P = Part(L, 7, 3)
        for x in (1, 2, 6, 7):
            for z in (0, 2):
                P.set(x, 0, z, wheel)
        P.fill(0, 1, 0, 8, 1, 2, B('gray_concrete'))
        P.fill(0, 2, 0, 5, 4, 2, body)           # carroceria
        P.fill(1, 3, 1, 4, 3, 1, AIR)
        P.fill(6, 2, 0, 8, 3, 2, body)           # cabine
        P.fill(6, 3, 0, 7, 3, 2, glass)
        P.set(6, 3, 1, AIR)
        P.fill(6, 4, 0, 8, 4, 2, body)
        P.set(8, 2, 0, B('yellow_concrete'))
        P.set(8, 2, 2, B('yellow_concrete'))
    return P


# ------------------------------------------------------------------ pos-processamento
CONNECT_FAMILY = ('planks', 'concrete', 'brick', 'terracotta', 'stone', 'log', 'sandstone',
                  'glass', 'bars', 'fence', 'pane', 'wool', 'quartz', 'andesite', 'cobble',
                  'gravel', 'dirt', 'grass_block', 'iron_block', 'bookshelf')
NO_CONNECT = ('stairs', 'slab', 'door', 'gate', 'button', 'plate', 'trapdoor')


def solid_for_connect(blk):
    if blk is None:
        return False
    n = bname(blk)
    if any(k in n for k in NO_CONNECT):
        return False
    return any(k in n for k in CONNECT_FAMILY)


def finalize_connections(blocks):
    """Define north/south/east/west das cercas, vidracas e grades."""
    out = {}
    for (x, y, z), blk in blocks.items():
        n = bname(blk)
        if (n.endswith('_pane') or n.endswith('_fence') or n == 'iron_bars' or n == 'glass_pane'):
            d = dict(blk[1])
            for face, (dx, dz) in DIRV.items():
                nb = blocks.get((x + dx, y, z + dz))
                ok = solid_for_connect(nb)
                if nb is not None and 'fence_gate' in bname(nb):
                    ok = True
                if ok:
                    d[face] = 'true'
            out[(x, y, z)] = (blk[0], tuple(sorted(d.items())))
    blocks.update(out)


# ------------------------------------------------------------------ exportacao
def export(path, G, rng, zombies=0):
    """G e uma Part completa (com terreno/ar). Escreve o .nbt."""
    finalize_connections(G.b)

    # zumbis: posicoes validas (chao solido, 2 blocos de ar acima)
    ents = list(G.ents)
    if zombies:
        cand_in, cand_out = [], []
        for x in range(1, G.w - 1):
            for z in range(1, G.d - 1):
                ground = G.get(x, F, z)
                if ground is None or ground == AIR:
                    continue
                if bname(ground) in ('water',):
                    continue
                if G.get(x, F + 1, z) not in (None, AIR) or G.get(x, F + 2, z) not in (None, AIR):
                    continue
                roofed = any(G.get(x, y, z) not in (None, AIR) for y in range(F + 3, F + 12))
                (cand_in if roofed else cand_out).append((x, z))
        rng.shuffle(cand_in)
        rng.shuffle(cand_out)
        nin = int(zombies * 0.55)
        picks = cand_in[:nin] + cand_out[:zombies - min(nin, len(cand_in))]
        for (x, z) in picks:
            ents.append((x, F + 1, z, zombie_nbt()))

    palette, plist = {}, []
    blocks = List[Compound]()
    for (x, y, z) in sorted(G.b.keys()):
        blk = G.b[(x, y, z)]
        if blk not in palette:
            palette[blk] = len(plist)
            plist.append(blk)
        e = Compound({'pos': List[Int]([Int(x), Int(y), Int(z)]), 'state': Int(palette[blk])})
        if (x, y, z) in G.n:
            e['nbt'] = G.n[(x, y, z)]
        blocks.append(e)
    pal = List[Compound]()
    for (name, props) in plist:
        c = Compound({'Name': String(name)})
        if props:
            c['Properties'] = Compound({k: String(v) for k, v in props})
        pal.append(c)
    el = List[Compound]()
    for (x, y, z, nbt) in ents:
        el.append(Compound({
            'blockPos': List[Int]([Int(x), Int(y), Int(z)]),
            'pos': List[Double]([Double(x + 0.5), Double(y), Double(z + 0.5)]),
            'nbt': nbt,
        }))
    root = Compound({
        'DataVersion': Int(DATA_VERSION),
        'size': List[Int]([Int(G.w), Int(G.h), Int(G.d)]),
        'palette': pal,
        'blocks': blocks,
        'entities': el,
    })
    nbtlib.File(root, gzipped=True).save(path)
    chests = sum(1 for k, v in G.b.items() if bname(v) in ('chest', 'barrel') and k in G.n)
    return dict(blocks=len(G.b), palette=len(plist), chests=chests, zombies=len([e for e in ents]))


# ------------------------------------------------------------------ chao / terreno base
def base_terrain(w, d, surface_choices, height=None):
    """Cria o Part global: fundacao, camada de superficie e ar por cima."""
    H = height or (F + CARVE + 12)
    G = Part(w, H, d)
    return G


def fill_ground(G, rng, choices, x1=0, z1=0, x2=None, z2=None):
    x2 = G.w - 1 if x2 is None else x2
    z2 = G.d - 1 if z2 is None else z2
    names = [c for c, wt in choices for _ in range(wt)]
    for x in range(x1, x2 + 1):
        for z in range(z1, z2 + 1):
            G.set(x, F, z, B(rng.choice(names)))


def init_volume(G, found_block='dirt'):
    """Fundacao (y<F), e ar de F+1 ate F+CARVE."""
    for x in range(G.w):
        for z in range(G.d):
            for y in range(F):
                G.set(x, y, z, B('stone' if y < F - 3 else found_block))
            for y in range(F + 1, F + CARVE + 1):
                G.set(x, y, z, AIR)


# ------------------------------------------------------------------ estilos
ROOFS = {
    'dark_oak': ('dark_oak_stairs', 'dark_oak_planks', 'dark_oak_slab'),
    'stone_brick': ('stone_brick_stairs', 'stone_bricks', 'stone_brick_slab'),
    'brick': ('brick_stairs', 'bricks', 'brick_slab'),
    'sandstone': ('sandstone_stairs', 'sandstone', 'sandstone_slab'),
    'cobblestone': ('cobblestone_stairs', 'cobblestone', 'cobblestone_slab'),
    'spruce': ('spruce_stairs', 'spruce_planks', 'spruce_slab'),
}
STYLES = [
    dict(wall='oak_planks', corner='spruce_log', floor='spruce_planks', roof='dark_oak', weather='mossy_cobblestone', door='spruce'),
    dict(wall='bricks', corner='stone_bricks', floor='oak_planks', roof='stone_brick', weather='cracked_stone_bricks', door='dark_oak'),
    dict(wall='white_terracotta', corner='stripped_birch_log', floor='birch_planks', roof='brick', weather='cobblestone', door='birch'),
    dict(wall='smooth_sandstone', corner='cut_sandstone', floor='birch_planks', roof='sandstone', weather='sandstone', door='jungle'),
    dict(wall='light_gray_concrete', corner='gray_concrete', floor='stone', roof='cobblestone', weather='andesite', door='acacia'),
    dict(wall='spruce_planks', corner='stripped_spruce_log', floor='dark_oak_planks', roof='spruce', weather='dark_oak_planks', door='oak'),
]


def shell(rng, w, d, floors, H, st, roof='gable', win_rows=(2,), win_step=3, doorx=None,
          door_wide=False, big_front=False, weather=0.06, holes=2, windows=True):
    """Casca de uma construcao. Porta na parede sul (z=d-1).
    Retorna (Part, info)."""
    top = floors * H
    if roof == 'gable':
        hh = top + (d + 1) // 2 + 3
    else:
        hh = top + 4
    P = Part(w, hh, d)
    wall = B(st['wall'])
    corner = B(st['corner'])
    floorb = B(st['floor'])
    P.fill(0, 0, 0, w - 1, 0, d - 1, floorb)
    # paredes
    for y in range(1, top + 1):
        for x in range(w):
            for z in (0, d - 1):
                P.set(x, y, z, wall)
        for z in range(d):
            for x in (0, w - 1):
                P.set(x, y, z, wall)
    # desgaste
    if st.get('weather') and weather:
        wb = B(st['weather'])
        for (x, y, z), blk in list(P.b.items()):
            if blk == wall and y >= 1 and rng.random() < weather:
                P.set(x, y, z, wb)
    # cantos
    for (x, z) in ((0, 0), (w - 1, 0), (0, d - 1), (w - 1, d - 1)):
        for y in range(1, top + 1):
            P.set(x, y, z, corner)
    # andares
    for f in range(1, floors):
        P.fill(1, f * H, 1, w - 2, f * H, d - 2, floorb)
    # teto / telhado
    if roof == 'gable':
        stairs, full, slab = ROOFS[st['roof']]
        P.fill(1, top, 1, w - 2, top, d - 2, floorb)
        for l in range(0, (d + 1) // 2 + 1):
            left, right = l, d - 1 - l
            if left > right:
                break
            y = top + l
            for x in range(w):
                if left < right:
                    P.set(x, y, left, B(stairs, facing='north'))
                    P.set(x, y, right, B(stairs, facing='south'))
                else:
                    P.set(x, y, left, B(full))
            if l >= 1:
                for z in range(left + 1, right):
                    P.set(0, y, z, wall)
                    P.set(w - 1, y, z, wall)
    else:
        P.fill(0, top, 0, w - 1, top, d - 1, floorb)
        slab_b = B(ROOFS.get(st['roof'], ROOFS['stone_brick'])[2])
        P.ring(0, 0, w - 1, d - 1, top + 1, top + 1, slab_b)
    # porta
    dx = w // 2 if doorx is None else doorx
    kind = st['door']
    if door_wide:
        for xx, hg in ((dx - 1, 'left'), (dx, 'right')):
            P.set(xx, 1, d - 1, AIR)
            P.set(xx, 2, d - 1, AIR)
            door(P, xx, d - 1, 'south', kind, opened=rng.random() < 0.4, hinge=hg)
    else:
        P.set(dx, 1, d - 1, AIR)
        P.set(dx, 2, d - 1, AIR)
        door(P, dx, d - 1, 'south', kind, opened=rng.random() < 0.35)
    # janelas
    if windows:
        for f in range(floors):
            for wy in win_rows:
                y = f * H + wy
                for x in range(2, w - 2, win_step):
                    for z in (0, d - 1):
                        if z == d - 1 and f == 0 and abs(x - dx) <= (2 if door_wide else 1):
                            continue
                        _window(P, rng, x, y, z, big_front and z == d - 1)
                for z in range(2, d - 2, win_step):
                    for x in (0, w - 1):
                        _window(P, rng, x, y, z, False)
    # buracos de desgaste
    for _ in range(holes):
        x = rng.choice([0, w - 1]) if rng.random() < 0.5 else rng.randrange(2, w - 2)
        z = rng.randrange(2, d - 2) if x in (0, w - 1) else rng.choice([0, d - 1])
        y = rng.randrange(1, top)
        if (x, z) != (dx, d - 1):
            P.set(x, y, z, AIR)
    # teias de aranha
    for _ in range(max(2, (w * d) // 25)):
        x = rng.randrange(1, w - 1)
        z = rng.randrange(1, d - 1)
        f = rng.randrange(floors)
        P.set(x, f * H + H - 1, z, B('cobweb'))
    return P, dict(top=top, H=H, doorx=dx, floors=floors, w=w, d=d, wall=wall)


def _window(P, rng, x, y, z, big):
    r = rng.random()
    if big:
        P.set(x, y, z, B('glass') if r > 0.25 else AIR)
        P.set(x, y + 1, z, B('glass') if r > 0.25 else AIR)
        P.set(x - 1, y, z, B('glass') if r > 0.25 else AIR)
        P.set(x + 1, y, z, B('glass') if r > 0.25 else AIR)
        return
    P.set(x, y, z, B('glass_pane') if r > 0.22 else AIR)


def interior_stairs(P, info, stair='oak_stairs'):
    """Escada na parede oeste (x=1), subindo para o norte. Exige d>=8."""
    w, d, H, floors = info['w'], info['d'], info['H'], info['floors']
    z0 = d - 2
    for f in range(floors - 1):
        base = f * H
        up = (f + 1) * H
        P.set(1, up, z0 - 1, AIR)
        P.set(1, up, z0 - 2, AIR)
        for k in range(4):
            P.set(1, base + 1 + k, z0 - k, B(stair, facing='south'))


def partition_x(P, info, x, z1, z2, door_z, block):
    for f in range(info['floors']):
        for y in range(f * info['H'] + 1, f * info['H'] + info['H']):
            for z in range(z1, z2 + 1):
                if z == door_z and y <= f * info['H'] + 2:
                    continue
                P.set(x, y, z, block)


def lamp_post(P, x, z, rng, y0=1, broken=0.35):
    for y in range(y0, y0 + 4):
        P.set(x, y, z, B('iron_bars'))
    if rng.random() > broken:
        P.set(x, y0 + 4, z, B('lantern'))
