# só vira canteiro se o bloco olhado é terra arada e o espaço de cima está livre
execute align xyz unless block ~ ~ ~ minecraft:farmland run return 0
execute align xyz positioned ~0.5 ~1 ~0.5 if block ~ ~ ~ #plantio:atravessavel unless entity @e[type=minecraft:interaction,tag=pl_planta,distance=..0.6] run function plantio:criar
