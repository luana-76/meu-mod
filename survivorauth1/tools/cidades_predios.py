#!/usr/bin/env python3
"""Construcoes individuais. Todas retornam um Part com a porta virada para o SUL."""
from cidades_lib import *

HOUSE_LOOT = [('comum', 62), ('medico', 14), ('municao', 10), ('armas', 6), ('militar', 8)]


def pick(rng, table):
    names = [n for n, w in table for _ in range(w)]
    return rng.choice(names)


def house(rng, w=10, d=9, floors=1, loot=None):
    st = rng.choice(STYLES)
    P, info = shell(rng, w, d, floors, 4, st, 'gable')
    H = 4
    # moveis terreo
    if floors > 1 and d >= 8 and w >= 6:
        interior_stairs(P, info)
    cx, cz = w // 2 + 1, d // 2
    table(P, cx, 1, cz)
    P.set(cx - 1, 1, cz, B('spruce_stairs', facing='east'))
    P.set(cx + 1, 1, cz, B('spruce_stairs', facing='west'))
    P.set(w - 2, 1, d - 2, B('furnace', facing='north'))
    P.set(w - 3, 1, d - 2, B('crafting_table'))
    chest(P, w - 2, 1, 1, 'south', loot or pick(rng, HOUSE_LOOT))
    if floors == 1:
        bed(P, 2, 1, 2, 'north', rng.choice(COLORS))
        if rng.random() < 0.5:
            chest(P, 3, 1, 1, 'south', pick(rng, HOUSE_LOOT))
    else:
        by = H + 1
        bed(P, w - 3, by, 2, 'north', rng.choice(COLORS))
        bed(P, 3, by, 2, 'north', rng.choice(COLORS))
        chest(P, w - 2, by, 1, 'south', loot or pick(rng, HOUSE_LOOT))
        P.set(w // 2, by, 1, B('bookshelf'))
        P.set(w // 2 + 1, by, 1, B('bookshelf'))
    return P


def apartment(rng, w=16, d=11, floors=3):
    st = dict(wall='gray_concrete', corner='stone_bricks', floor='smooth_stone', roof='stone_brick',
              weather='cracked_stone_bricks', door='dark_oak')
    P, info = shell(rng, w, d, floors, 4, st, 'flat', win_rows=(2, 3), win_step=3, holes=4)
    H = 4
    interior_stairs(P, info)
    wallb = B('light_gray_concrete')
    for x in (w // 3 + 1, 2 * w // 3):
        partition_x(P, info, x, 1, d - 2, (d // 2) - 1, wallb)
    for f in range(floors):
        y = f * H + 1
        chest(P, w // 3 - 1, y, 1, 'south', pick(rng, HOUSE_LOOT))
        chest(P, w - 2, y, 1, 'south', pick(rng, HOUSE_LOOT))
        if rng.random() < 0.6:
            chest(P, w // 2, y, d - 2, 'north', pick(rng, HOUSE_LOOT))
        bed(P, w // 3 + 3, y, 2, 'north', rng.choice(COLORS))
        bed(P, 2 * w // 3 + 2, y, 2, 'north', rng.choice(COLORS))
        P.set(3, y, d - 2, B('furnace', facing='north'))
        P.set(4, y, d - 2, B('crafting_table'))
    return P


def supermarket(rng, w=22, d=14):
    st = dict(wall='white_concrete', corner='gray_concrete', floor='light_gray_concrete', roof='stone_brick',
              weather='light_gray_concrete', door='birch')
    P, info = shell(rng, w, d, 1, 5, st, 'flat', win_rows=(2, 3), win_step=4, door_wide=True,
                    big_front=True, holes=3)
    # prateleiras = barris com loot
    for z in (3, 6, 9):
        for x in range(3, w - 3):
            if (x + z) % 5 == 0:
                continue
            loot = 'comum' if rng.random() < 0.42 else None
            barrel(P, x, 1, z, loot)
            if loot is None and rng.random() < 0.5:
                P.set(x, 2, z, B('oak_trapdoor', facing='north', half='bottom', open=True))
    # caixas
    for x in (3, 6, 9):
        P.set(x, 1, d - 3, B('stone_brick_slab'))
        P.set(x, 2, d - 3, B('oak_pressure_plate'))
    chest(P, w - 2, 1, 1, 'south', 'comum')
    chest(P, w - 3, 1, 1, 'south', 'comum')
    chest(P, w - 2, 1, 2, 'west', 'medico')
    # letreiro
    for x in range(w // 2 - 3, w // 2 + 4):
        P.set(x, 4, d - 1, B('red_concrete'))
    return P


def hospital(rng, w=22, d=16):
    st = dict(wall='white_concrete', corner='light_gray_concrete', floor='smooth_quartz', roof='stone_brick',
              weather='light_gray_concrete', door='birch')
    P, info = shell(rng, w, d, 2, 4, st, 'flat', win_rows=(2, 3), win_step=3, door_wide=True, holes=3)
    H = 4
    interior_stairs(P, info)
    for f in range(2):
        y = f * H + 1
        for i, x in enumerate(range(4, w - 3, 3)):
            if x > w - 4:
                break
            bed(P, x, y, 2, 'north', 'white')
            if i % 2 == 0:
                chest(P, x + 1, y, 1, 'south', 'medico')
        for x in range(5, w - 4, 4):
            P.set(x, y, d - 3, B('white_carpet'))
    P.set(w - 2, 1, d - 2, B('cauldron'))
    chest(P, 3, 1, d - 3, 'north', 'medico')
    chest(P, w - 2, H + 1, d - 3, 'north', 'medico')
    # cruz vermelha na fachada
    cx = w // 2
    yc = 6
    for dy in (-1, 0, 1):
        P.set(cx, yc + dy, d - 1, B('red_concrete'))
    for dx in (-1, 1):
        P.set(cx + dx, yc, d - 1, B('red_concrete'))
    return P


def police(rng, w=16, d=11):
    st = dict(wall='stone_bricks', corner='polished_andesite', floor='gray_concrete', roof='stone_brick',
              weather='cracked_stone_bricks', door='dark_oak')
    P, info = shell(rng, w, d, 2, 4, st, 'flat', win_rows=(2,), win_step=3, holes=2)
    H = 4
    interior_stairs(P, info)
    # faixa azul
    for x in range(w):
        for z in (0, d - 1):
            if (x, 3, z) in P.b and P.b[(x, 3, z)] == B('stone_bricks'):
                P.set(x, 3, z, B('blue_concrete'))
    # celas
    for y in (1, 2, 3):
        for z in range(1, d - 1):
            P.set(w - 5, y, z, B('iron_bars'))
        for z in (4, 7):
            for x in range(w - 4, w - 1):
                P.set(x, y, z, B('iron_bars'))
    for z in (2, 5, 8):
        P.set(w - 5, 1, z, AIR)
        P.set(w - 5, 2, z, AIR)
    chest(P, w - 2, 1, 1, 'south', 'militar')
    chest(P, w - 2, 1, 5, 'south', 'municao')
    chest(P, 3, 1, 1, 'south', 'armas')
    chest(P, 5, 1, 1, 'south', 'armas')
    chest(P, 7, 1, 1, 'south', 'municao')
    table(P, 6, 1, 5, 'dark_oak_pressure_plate', 'dark_oak_fence')
    chest(P, 3, H + 1, 1, 'south', 'armas')
    chest(P, w - 3, H + 1, 1, 'south', 'militar')
    return P


def fire_station(rng, w=16, d=12):
    st = dict(wall='red_terracotta', corner='bricks', floor='light_gray_concrete', roof='brick',
              weather='bricks', door='dark_oak')
    P, info = shell(rng, w, d, 1, 6, st, 'flat', win_rows=(3,), win_step=4, holes=2)
    # portao da garagem (abertura 8x4 na parede sul)
    for x in range(2, 10):
        for y in range(1, 5):
            P.set(x, y, d - 1, AIR)
    # caminhao de bombeiro
    truck = vehicle(rng, 'truck', 'red')
    P.paste(truck, 3, 1, 1, rot=1)
    chest(P, w - 2, 1, 1, 'south', 'comum')
    chest(P, w - 2, 1, d - 3, 'north', 'militar')
    barrel(P, w - 3, 1, 1, 'comum')
    return P


def school(rng, w=24, d=12):
    st = dict(wall='yellow_terracotta', corner='white_concrete', floor='birch_planks', roof='stone_brick',
              weather='orange_terracotta', door='birch')
    P, info = shell(rng, w, d, 1, 5, st, 'flat', win_rows=(2, 3), win_step=3, holes=2, door_wide=True)
    for x in range(3, w - 3, 4):
        for z in (4, 7):
            for dz in (0,):
                P.set(x, 1, z + dz, B('spruce_fence'))
                P.set(x, 2, z + dz, B('spruce_pressure_plate'))
                P.set(x, 1, z + 1, B('oak_stairs', facing='north'))
    for x in range(7, w - 7):
        P.set(x, 2, 1, B('black_concrete'))
        P.set(x, 3, 1, B('black_concrete'))
    chest(P, 2, 1, 1, 'south', 'comum')
    chest(P, w - 3, 1, 1, 'south', 'comum')
    chest(P, w - 3, 1, d - 3, 'north', 'medico')
    return P


def church(rng):
    w, d = 9, 16
    st = dict(wall='stone_bricks', corner='cobblestone', floor='stone_bricks', roof='stone_brick',
              weather='mossy_stone_bricks', door='spruce')
    P, info = shell(rng, w, d, 1, 6, st, 'gable', win_rows=(3,), win_step=3, holes=2, weather=0.1)
    # bancos
    for z in range(4, d - 3, 2):
        for x in (2, 3, 5, 6):
            P.set(x, 1, z, B('spruce_stairs', facing='north'))
    # altar
    P.fill(3, 1, 1, 5, 1, 1, B('quartz_slab'))
    P.set(4, 2, 1, B('candle'))
    chest(P, 4, 1, 2, 'south', 'comum')
    chest(P, 1, 1, 1, 'south', 'medico')
    # torre do sino (5x5) na fachada
    tw = 5
    T = Part(tw, 22, tw)
    T.fill(0, 0, 0, tw - 1, 0, tw - 1, B('stone_bricks'))
    T.ring(0, 0, tw - 1, tw - 1, 1, 13, B('stone_bricks'))
    for (x, z) in ((0, 0), (4, 0), (0, 4), (4, 4)):
        for y in range(1, 14):
            T.set(x, y, z, B('cobblestone'))
    for y in (4, 8, 11):
        T.set(2, y, 0, B('iron_bars'))
        T.set(0, y, 2, B('iron_bars'))
        T.set(4, y, 2, B('iron_bars'))
        T.set(2, y, 4, B('iron_bars'))
    T.fill(0, 14, 0, tw - 1, 14, tw - 1, B('dark_oak_planks'))
    T.fill(1, 15, 1, 3, 15, 3, B('dark_oak_planks'))
    T.set(2, 16, 2, B('dark_oak_planks'))
    T.set(2, 17, 2, B('lightning_rod'))
    for y in range(1, 14):          # escada de mao dentro da torre
        T.set(2, y, 3, B('ladder', facing='north'))
    for y in range(1, 14):
        T.set(2, y, 2, AIR)
    T.set(2, 14, 3, AIR)
    # porta de entrada da torre -> junta ao corpo da igreja (abre passagem)
    P2 = Part(w, 24, d + tw - 1)
    P2.paste(P, 0, 0, 0)
    P2.paste(T, (w - tw) // 2, 0, d - 1)
    # passagem entre nave e torre
    for y in (1, 2):
        P2.set(w // 2, y, d - 1, AIR)
    # a porta da igreja agora fica na face sul da torre
    for y in (1, 2):
        P2.set(w // 2, y, d + tw - 2, AIR)
    door(P2, w // 2, d + tw - 2, 'south', 'spruce')
    return P2


def gas_station(rng):
    W, D = 24, 22
    P = Part(W, 10, D)
    P.fill(0, 0, 0, W - 1, 0, D - 1, B('gray_concrete'))
    # cobertura sobre as bombas (z 10..19)
    for (x, z) in ((2, 11), (2, 18), (19, 11), (19, 18)):
        for y in range(1, 6):
            P.set(x, y, z, B('light_gray_concrete'))
    P.fill(1, 6, 10, 20, 6, 19, B('white_concrete'))
    P.fill(1, 6, 10, 20, 6, 10, B('red_concrete'))
    P.fill(1, 6, 19, 20, 6, 19, B('red_concrete'))
    # bombas
    for x in (6, 10, 14):
        for z in (13, 16):
            P.set(x, 1, z, B('iron_block'))
            P.set(x, 2, z, B('dispenser', facing='south'))
            P.set(x, 3, z, B('light_gray_concrete'))
    # loja (porta para o sul, de frente para as bombas)
    shop, info = shell(rng, 12, 8, 1, 4, dict(wall='white_concrete', corner='red_concrete', floor='light_gray_concrete',
                                              roof='stone_brick', weather='gray_concrete', door='birch'),
                       'flat', win_rows=(2,), win_step=3, big_front=True, holes=1)
    for x in range(2, 10, 2):
        barrel(shop, x, 1, 2, 'comum')
        barrel(shop, x, 1, 5, 'comum' if rng.random() < 0.6 else None)
    chest(shop, 10, 1, 1, 'south', 'comum')
    chest(shop, 10, 1, 2, 'west', 'municao')
    P.paste(shop, 11, 0, 0, rot=0)
    return P


def well(rng):
    P = Part(5, 6, 5)
    P.fill(0, 0, 0, 4, 0, 4, B('gravel'))
    for x in range(1, 4):
        for z in range(1, 4):
            P.set(x, 0, z, B('cobblestone'))
            P.set(x, 1, z, B('cobblestone'))
    P.set(2, 1, 2, AIR)
    P.set(2, 0, 2, B('water'))
    for (x, z) in ((1, 1), (3, 1), (1, 3), (3, 3)):
        P.set(x, 2, z, B('oak_fence'))
        P.set(x, 3, z, B('oak_fence'))
    P.fill(1, 4, 1, 3, 4, 3, B('spruce_slab'))
    return P


def barn(rng, w=14, d=16):
    st = dict(wall='dark_oak_planks', corner='spruce_log', floor='coarse_dirt', roof='spruce',
              weather='spruce_planks', door='dark_oak')
    P, info = shell(rng, w, d, 1, 6, st, 'gable', win_rows=(3,), win_step=4, holes=3, windows=True)
    # portao grande aberto (3x4)
    cx = w // 2
    for x in (cx - 1, cx, cx + 1):
        for y in range(1, 5):
            P.set(x, y, d - 1, AIR)
    for x in range(2, w - 2, 3):
        for z in (2, 3):
            P.set(x, 1, z, B('hay_block', axis='y'))
            if rng.random() < 0.4:
                P.set(x, 2, z, B('hay_block', axis='y'))
    chest(P, w - 2, 1, d - 3, 'north', 'comum')
    chest(P, 1, 1, d - 3, 'north', 'comum')
    barrel(P, w - 2, 1, d - 5, 'comum')
    return P


def tent(rng, color='green'):
    L = 6
    P = Part(5, 5, L)
    wool = B(color + '_wool')
    for z in range(L):
        P.set(0, 1, z, wool)
        P.set(4, 1, z, wool)
        P.set(1, 2, z, wool)
        P.set(3, 2, z, wool)
        P.set(2, 3, z, wool)
    chest(P, 2, 1, 2, 'south', pick(rng, [('militar', 6), ('municao', 3), ('comum', 3)]))
    return P


def watchtower(rng):
    P = Part(5, 15, 5)
    for (x, z) in ((0, 0), (4, 0), (0, 4), (4, 4)):
        for y in range(1, 9):
            P.set(x, y, z, B('gray_concrete'))
    for y in range(1, 9):
        P.set(2, y, 2, B('gray_concrete'))
        P.set(2, y, 3, B('ladder', facing='south'))
    P.fill(0, 9, 0, 4, 9, 4, B('dark_oak_planks'))
    P.set(2, 9, 3, AIR)
    P.ring(0, 0, 4, 4, 10, 10, B('iron_bars'))
    for (x, z) in ((0, 0), (4, 0), (0, 4), (4, 4)):
        for y in range(10, 13):
            P.set(x, y, z, B('gray_concrete'))
    P.fill(0, 13, 0, 4, 13, 4, B('stone_brick_slab'))
    chest(P, 1, 10, 1, 'south', 'militar')
    return P


def barracks(rng, w=18, d=8):
    st = dict(wall='gray_concrete', corner='stone_bricks', floor='stone', roof='stone_brick',
              weather='cobblestone', door='dark_oak')
    P, info = shell(rng, w, d, 1, 4, st, 'flat', win_rows=(2,), win_step=3, holes=2)
    for x in range(2, w - 2, 3):
        bed(P, x, 1, 2, 'north', 'green')
    chest(P, w - 2, 1, d - 2, 'north', 'militar')
    chest(P, 1, 1, d - 2, 'north', 'municao')
    return P


def hq(rng, w=14, d=12):
    st = dict(wall='stone_bricks', corner='polished_andesite', floor='gray_concrete', roof='stone_brick',
              weather='cracked_stone_bricks', door='dark_oak')
    P, info = shell(rng, w, d, 2, 4, st, 'flat', win_rows=(2,), win_step=3, holes=1)
    interior_stairs(P, info)
    chest(P, w - 2, 1, 1, 'south', 'arsenal')
    chest(P, w - 3, 1, 1, 'south', 'arsenal')
    chest(P, 3, 1, 1, 'south', 'militar')
    chest(P, 5, 1, 1, 'south', 'municao')
    chest(P, w - 2, 5, 1, 'south', 'arsenal')
    chest(P, 4, 5, 1, 'south', 'militar')
    table(P, 6, 1, 5, 'dark_oak_pressure_plate', 'dark_oak_fence')
    return P


def hangar(rng, w=24, d=18):
    st = dict(wall='light_gray_concrete', corner='gray_concrete', floor='gray_concrete', roof='stone_brick',
              weather='gray_concrete', door='acacia')
    P, info = shell(rng, w, d, 1, 8, st, 'flat', win_rows=(5,), win_step=4, holes=2)
    cx = w // 2
    for x in range(cx - 5, cx + 5):
        for y in range(1, 7):
            P.set(x, y, d - 1, AIR)
    truck = vehicle(rng, 'truck', 'green')
    P.paste(truck, 3, 1, 2, rot=1)
    chest(P, w - 2, 1, 1, 'south', 'arsenal')
    chest(P, w - 3, 1, 1, 'south', 'municao')
    chest(P, w - 2, 1, 4, 'west', 'militar')
    for z in range(2, 10, 2):
        barrel(P, w - 2, 1, z + 4, 'municao')
    return P


def helipad(rng, s=11):
    P = Part(s, 2, s)
    P.fill(0, 0, 0, s - 1, 0, s - 1, B('gray_concrete'))
    c = s // 2
    for i in range(s):
        for j in range(s):
            r = max(abs(i - c), abs(j - c))
            if r == c:
                P.set(i, 0, j, B('yellow_concrete'))
    for dz in range(-2, 3):
        P.set(c - 1, 0, c + dz, B('white_concrete'))
        P.set(c + 1, 0, c + dz, B('white_concrete'))
    P.set(c, 0, c, B('white_concrete'))
    return P


def helicopter_wreck(rng):
    P = Part(11, 8, 13)
    g = B('gray_concrete')
    k = B('black_concrete')
    P.fill(2, 1, 3, 6, 3, 8, g)
    P.fill(3, 2, 4, 5, 2, 7, AIR)
    for z in range(4, 8):
        P.set(2, 2, z, B('tinted_glass'))
    P.fill(3, 2, 2, 5, 2, 2, B('tinted_glass'))
    P.fill(4, 2, 9, 4, 2, 12, g)
    P.set(4, 3, 12, g)
    P.set(4, 4, 12, g)
    P.set(4, 4, 5, k)
    for i in range(-4, 5):
        P.set(4 + i, 5, 5, B('iron_bars'))
    P.set(4, 5, 5, k)
    chest(P, 3, 1, 5, 'east', 'arsenal')
    chest(P, 5, 1, 6, 'west', 'militar')
    return P
