#!/usr/bin/env python3
"""
Gera as estruturas estilo DayZ (cidade, vila, base militar, posto, queda de helicoptero)
e os arquivos de worldgen do datapack 'zs'.

Uso:  python3 tools/gerar_cidades.py [pasta_resources]
Padrao: ../main/resources
Requer: pip install nbtlib
"""
import json
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cidades_lib import *
import cidades_predios as PR

_args = [a for a in sys.argv[1:] if not a.startswith('--')]
RES = _args[0] if _args else os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'main', 'resources')
RES = os.path.abspath(RES)

GROUND = [('grass_block', 60), ('coarse_dirt', 25), ('gravel', 15)]
ASPHALT = [('gray_concrete', 80), ('stone', 10), ('andesite', 6), ('gravel', 4)]
BASEGROUND = [('gravel', 50), ('stone', 20), ('coarse_dirt', 20), ('andesite', 10)]


def new_ground(w, d, rng, choices=GROUND):
    G = Part(w, F + CARVE + 12, d)
    init_volume(G)
    fill_ground(G, rng, choices)
    return G


def put(G, part, x, z, rot=0, y=F):
    G.paste(part, x, y, z, rot)


def put_vehicle(G, rng, x, z, rot=0, kind='car', color=None):
    put(G, vehicle(rng, kind, color), x, z, rot, y=F + 1)


def asphalt(rng):
    names = [c for c, w in ASPHALT for _ in range(w)]
    return B(rng.choice(names))


def road(G, rng, axis, start, length_from, length_to, width=7, sidewalks=True):
    """axis 'x' = estrada ao longo de X (ocupa z start..start+width-1)."""
    for t in range(length_from, length_to + 1):
        for u in range(width):
            x, z = (t, start + u) if axis == 'x' else (start + u, t)
            if not (0 <= x < G.w and 0 <= z < G.d):
                continue
            if sidewalks and u in (0, width - 1):
                blk = B('light_gray_concrete') if rng.random() > 0.08 else B('andesite')
            elif u == width // 2 and t % 4 < 2:
                blk = B('yellow_concrete')
            else:
                blk = asphalt(rng)
            G.set(x, F, z, blk)


def decorate(G, rng, density=0.05):
    for x in range(G.w):
        for z in range(G.d):
            g = G.get(x, F, z)
            if g is not None and bname(g) == 'grass_block' and G.get(x, F + 1, z) == AIR:
                r = rng.random()
                if r < density:
                    G.set(x, F + 1, z, B('short_grass'))


def dead_tree(rng):
    P = Part(5, 9, 5)
    h = rng.randrange(5, 8)
    for y in range(1, h + 1):
        P.set(2, y, 2, B('stripped_oak_log', axis='y'))
    P.set(1, h - 1, 2, B('oak_log', axis='x'))
    P.set(0, h - 1, 2, B('oak_log', axis='x'))
    P.set(2, h - 2, 3, B('oak_log', axis='z'))
    P.set(2, h - 2, 4, B('oak_log', axis='z'))
    P.set(3, h, 2, B('oak_log', axis='x'))
    return P


def lamps(G, rng, positions):
    for (x, z) in positions:
        for y in range(F + 1, F + 5):
            G.set(x, y, z, B('iron_bars'))
        if rng.random() > 0.4:
            G.set(x, F + 5, z, B('lantern'))


def house_mix(rng, w=None, d=None, floors=None):
    w = w or rng.choice([9, 10])
    d = d or rng.choice([8, 9])
    floors = floors or (2 if rng.random() < 0.45 else 1)
    return PR.house(rng, w, d, floors)


# ====================================================================== CIDADE
def build_cidade(rng):
    S = 100
    G = new_ground(S, S, rng)
    bands = [0, 31, 62, 93]
    for b in bands:
        road(G, rng, 'x', b, 0, S - 1)
        road(G, rng, 'z', b, 0, S - 1)
    # cruzamentos: asfalto cheio
    for bx in bands:
        for bz in bands:
            for x in range(bx, bx + 7):
                for z in range(bz, bz + 7):
                    G.set(x, F, z, asphalt(rng))

    def block(i, j):
        return 7 + 31 * i, 7 + 31 * j

    # (0,0) e (2,0) e (2,2)-> casas
    def casas(ox, oz):
        for k, x in enumerate((ox + 1, ox + 13)):
            put(G, house_mix(rng, d=9), x, oz + 1, 2)
            put(G, house_mix(rng, d=9), x, oz + 14, 0)
        put_vehicle(G, rng, ox + 11 - 2, oz + 10, 0)

    casas(*block(0, 0))
    casas(*block(2, 0))
    # (1,0) mercado + estacionamento
    ox, oz = block(1, 0)
    put(G, PR.supermarket(rng), ox + 1, oz + 1, 0)
    for k in range(4):
        put_vehicle(G, rng, ox + 1 + k * 6, oz + 18 + rng.randrange(0, 3), rng.choice([0, 2]))
    # (0,1) escola
    ox, oz = block(0, 1)
    put(G, PR.school(rng), ox, oz + 2, 0)
    put_vehicle(G, rng, ox + 3, oz + 18, 0, 'truck', 'yellow')
    put_vehicle(G, rng, ox + 14, oz + 19, 0)
    put(G, dead_tree(rng), ox + 18, oz + 17)
    # (1,1) praca com igreja e poco
    ox, oz = block(1, 1)
    put(G, PR.church(rng), ox + 7, oz + 1, 0)
    put(G, PR.well(rng), ox + 18, oz + 8)
    put(G, dead_tree(rng), ox + 1, oz + 3)
    put(G, dead_tree(rng), ox + 2, oz + 15)
    # (2,1) hospital
    ox, oz = block(2, 1)
    put(G, PR.hospital(rng), ox + 1, oz + 2, 0)
    put_vehicle(G, rng, ox + 3, oz + 20, 0, 'car', 'white')
    put_vehicle(G, rng, ox + 12, oz + 20, 0, 'car', 'white')
    # (0,2) predios de apartamentos
    ox, oz = block(0, 2)
    put(G, PR.apartment(rng), ox + 4, oz + 1, 2)
    put(G, PR.apartment(rng), ox + 4, oz + 12, 0)
    # (1,2) policia + bombeiros
    ox, oz = block(1, 2)
    put(G, PR.police(rng), ox + 4, oz + 1, 2)
    put(G, PR.fire_station(rng), ox + 4, oz + 12, 0)
    put_vehicle(G, rng, ox + 1, oz + 14, 1, 'car', 'blue')
    # (2,2) posto de gasolina
    ox, oz = block(2, 2)
    put(G, PR.gas_station(rng), ox, oz + 1, 0)
    put_vehicle(G, rng, ox + 8, oz + 1, 0, 'car')
    # carros abandonados nas ruas (evita cruzamentos)
    occupied = []

    def free(rect):
        x1, z1, x2, z2 = rect
        for (a, b, c, d) in occupied:
            if not (x2 < a or x1 > c or z2 < b or z1 > d):
                return False
        return True

    def in_intersection(x, z):
        return any(bx - 2 <= x <= bx + 8 for bx in bands) and any(bz - 2 <= z <= bz + 8 for bz in bands)

    tries = 0
    placed = 0
    while placed < 22 and tries < 400:
        tries += 1
        b = rng.choice(bands)
        t = rng.randrange(2, S - 8)
        lane = rng.choice([1, 3])
        if rng.random() < 0.5:   # estrada ao longo de X
            x, z, rot, rect = t, b + lane, 0, None
            rect = (x, z, x + 4, z + 2)
        else:
            x, z, rot = b + lane, t, 1
            rect = (x, z, x + 2, z + 4)
        if in_intersection(rect[0], rect[1]) or in_intersection(rect[2], rect[3]):
            continue
        if not free(rect):
            continue
        occupied.append(rect)
        put_vehicle(G, rng, x, z, rot, 'car' if rng.random() < 0.85 else 'truck')
        placed += 1
    # postes de luz
    pos = []
    for b in bands:
        for t in range(9, S - 6, 12):
            if not any(bx - 1 <= t <= bx + 7 for bx in bands):
                pos.append((t, b))
                pos.append((b, t))
                pos.append((t, b + 6))
                pos.append((b + 6, t))
    lamps(G, rng, pos)
    decorate(G, rng)
    return G


# ====================================================================== VILA
def build_vila(rng):
    W, D = 76, 52
    G = new_ground(W, D, rng)
    road(G, rng, 'x', 20, 0, W - 1)
    for x in (3, 16, 29, 42):
        put(G, house_mix(rng, d=9), x, 8, 0)
    put(G, PR.barn(rng), 57, 2, 0)
    for x in (3, 16, 29):
        put(G, house_mix(rng, d=9), x, 30, 2)
    put(G, PR.well(rng), 44, 31)
    put(G, house_mix(rng, d=9), 55, 30, 2)
    put(G, dead_tree(rng), 66, 33)
    put(G, dead_tree(rng), 8, 44)
    put_vehicle(G, rng, 12, 21, 0)
    put_vehicle(G, rng, 47, 23, 0)
    put_vehicle(G, rng, 62, 21, 0, 'truck', 'orange')
    lamps(G, rng, [(x, 20) for x in range(6, W - 4, 14)] + [(x, 26) for x in range(12, W - 4, 14)])
    decorate(G, rng, 0.07)
    return G


# ====================================================================== BASE MILITAR
def build_base(rng):
    S = 84
    G = new_ground(S, S, rng, BASEGROUND)
    road(G, rng, 'x', 38, 3, S - 4, sidewalks=False)
    road(G, rng, 'z', 38, 3, S - 1, sidewalks=False)
    # cerca
    for t in range(2, 82):
        for (x, z) in ((t, 2), (t, 81), (2, t), (81, t)):
            if z == 81 and 38 <= x <= 44:
                continue
            for y in range(F + 1, F + 4):
                G.set(x, y, z, B('iron_bars'))
            if t % 6 == 2:
                for y in range(F + 1, F + 5):
                    G.set(x, y, z, B('gray_concrete'))
    # torres
    for (x, z) in ((4, 4), (75, 4), (4, 75), (75, 75)):
        put(G, PR.watchtower(rng), x, z)
    put(G, PR.watchtower(rng), 34, 76)
    put(G, PR.watchtower(rng), 46, 76)
    # sacos de areia no portao
    for x in list(range(31, 34)) + list(range(50, 53)):
        for y in (1, 2):
            G.set(x, F + y, 72, B('sandstone'))
    # predios
    put(G, PR.barracks(rng), 8, 12, 0)
    put(G, PR.barracks(rng), 8, 26, 0)
    put(G, PR.hq(rng), 46, 6, 0)
    put(G, PR.hangar(rng), 56, 20, 0)
    put(G, PR.barracks(rng, 10, 7), 58, 68, 0)
    # tendas
    for k in range(4):
        put(G, PR.tent(rng, 'green'), 8 + k * 7, 50, 0)
    for k in range(3):
        put(G, PR.tent(rng, 'gray'), 10 + k * 8, 60, 2)
    put(G, PR.helipad(rng), 52, 50)
    # veiculos
    put_vehicle(G, rng, 6, 70, 0, 'truck', 'green')
    put_vehicle(G, rng, 20, 70, 0, 'truck', 'green')
    put_vehicle(G, rng, 33, 66, 0, 'car', 'green')
    put_vehicle(G, rng, 42, 8, 1, 'car', 'green')
    # mastro
    for y in range(F + 1, F + 10):
        G.set(47, y, 48, B('oak_fence'))
    G.fill(48, F + 8, 48, 50, F + 9, 48, B('red_wool'))
    lamps(G, rng, [(36, y) for y in range(10, 80, 14)] + [(46, y) for y in range(10, 80, 14)])
    decorate(G, rng, 0.02)
    return G


# ====================================================================== POSTO ISOLADO
def build_posto(rng):
    W, D = 40, 34
    G = new_ground(W, D, rng, [('gray_concrete', 50), ('stone', 20), ('gravel', 20), ('coarse_dirt', 10)])
    road(G, rng, 'x', 26, 0, W - 1)
    put(G, PR.gas_station(rng), 8, 2, 0)
    put_vehicle(G, rng, 34, 27, 0)
    put_vehicle(G, rng, 4, 30, 0, 'truck', 'white')
    put(G, dead_tree(rng), 3, 6)
    decorate(G, rng, 0.04)
    return G


# ====================================================================== QUEDA DE HELICOPTERO
def build_heli(rng):
    S = 32
    G = new_ground(S, S, rng)
    c = S // 2
    for x in range(S):
        for z in range(S):
            r = ((x - c) ** 2 + (z - c) ** 2) ** 0.5
            if r < 9 and rng.random() < (1.2 - r / 9):
                G.set(x, F, z, B(rng.choice(['coal_block', 'black_concrete', 'blackstone', 'coarse_dirt'])))
    put(G, PR.helicopter_wreck(rng), c - 5, c - 6, 0, y=F + 1)
    for (x, z, l) in ((6, 8, 'arsenal'), (24, 10, 'militar'), (10, 24, 'municao'), (22, 22, 'armas'), (c + 6, c - 2, 'militar')):
        chest(G, x, F + 1, z, rng.choice(['north', 'south', 'east', 'west']), l)
    decorate(G, rng, 0.03)
    return G


STRUCTS = [
    # nome, builder, zumbis, spacing, separation, salt, exclusao
    ('vila', build_vila, 10, 16, 6, 71011, ('cidade', 6)),
    ('cidade', build_cidade, 30, 34, 12, 71023, None),
    ('base_militar', build_base, 16, 56, 20, 71039, ('cidade', 8)),
    ('posto', build_posto, 3, 22, 8, 71047, ('cidade', 5)),
    ('helicoptero', build_heli, 5, 26, 10, 71053, ('cidade', 4)),
]


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def main():
    rng_master = random.Random(20260203)
    data = os.path.join(RES, 'data', 'zs')
    os.makedirs(os.path.join(data, 'structure'), exist_ok=True)
    previews = {}
    for name, builder, zombies, spacing, sep, salt, excl in STRUCTS:
        rng = random.Random(rng_master.random())
        G = builder(rng)
        out = os.path.join(data, 'structure', name + '.nbt')
        info = export(out, G, rng, zombies)
        previews[name] = G
        print('%-14s %3dx%2dx%3d  blocos=%-7d paleta=%-3d baus=%-3d zumbis=%d  %s KB' % (
            name, G.w, G.h, G.d, info['blocks'], info['palette'], info['chests'], info['zombies'],
            os.path.getsize(out) // 1024))
        # --- worldgen
        spawn = {}
        if name in ('cidade', 'vila', 'base_militar'):
            spawn = {'monster': {'bounding_box': 'full',
                                 'spawns': [{'type': 'minecraft:zombie', 'weight': 1, 'minCount': 2, 'maxCount': 4}]}}
        write_json(os.path.join(data, 'worldgen', 'structure', name + '.json'), {
            'type': 'minecraft:jigsaw',
            'biomes': '#zs:cidade_biomas',
            'step': 'surface_structures',
            'spawn_overrides': spawn,
            'terrain_adaptation': 'beard_thin',
            'start_pool': 'zs:' + name,
            'size': 1,
            'start_height': {'absolute': -(F + 1)},
            'project_start_to_heightmap': 'WORLD_SURFACE_WG',
            'max_distance_from_center': 80,
            'use_expansion_hack': False,
        })
        write_json(os.path.join(data, 'worldgen', 'template_pool', name + '.json'), {
            'fallback': 'minecraft:empty',
            'elements': [{
                'weight': 1,
                'element': {
                    'element_type': 'minecraft:single_pool_element',
                    'location': 'zs:' + name,
                    'processors': 'minecraft:empty',
                    'projection': 'rigid',
                },
            }],
        })
        placement = {'type': 'minecraft:random_spread', 'spacing': spacing, 'separation': sep, 'salt': salt}
        if excl:
            placement['exclusion_zone'] = {'other_set': 'zs:' + excl[0], 'chunk_count': excl[1]}
        write_json(os.path.join(data, 'worldgen', 'structure_set', name + '.json'), {
            'structures': [{'structure': 'zs:' + name, 'weight': 1}],
            'placement': placement,
        })
        # comando de teste
        with open(os.path.join(data, 'function', 'debug', name + '.mcfunction'), 'w', encoding='utf-8') as f:
            f.write('place structure zs:%s ~ ~ ~\n' % name)
    write_json(os.path.join(data, 'tags', 'worldgen', 'biome', 'cidade_biomas.json'), {
        'values': ['minecraft:plains', 'minecraft:sunflower_plains', 'minecraft:meadow', 'minecraft:forest',
                   'minecraft:flower_forest', 'minecraft:birch_forest', 'minecraft:old_growth_birch_forest',
                   'minecraft:taiga', 'minecraft:snowy_taiga', 'minecraft:snowy_plains', 'minecraft:savanna',
                   'minecraft:desert']
    })
    return previews


if __name__ == '__main__':
    previews = main()
    if '--preview' in sys.argv:
        import preview
        preview.render(previews, os.path.join(os.path.dirname(os.path.abspath(__file__)), 'preview'))
