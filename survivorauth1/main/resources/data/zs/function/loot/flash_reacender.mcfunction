# 2a piscada
execute as @e[type=minecraft:marker,tag=zs_flash] at @s if block ~ ~ ~ minecraft:air run setblock ~ ~ ~ minecraft:light[level=15]
execute as @e[type=minecraft:marker,tag=zs_flash] at @s run particle minecraft:end_rod ~ ~0.35 ~ 0.25 0.35 0.25 0.12 14 force @a[distance=..64]
