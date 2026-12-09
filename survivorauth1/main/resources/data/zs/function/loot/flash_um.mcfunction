# Roda na arma (as/at o item). Marcador guarda o local da luz para remover depois.
execute if block ~ ~ ~ minecraft:air run summon minecraft:marker ~ ~ ~ {Tags:["zs_flash"]}
execute if block ~ ~ ~ minecraft:air run setblock ~ ~ ~ minecraft:light[level=15]
particle minecraft:end_rod ~ ~0.35 ~ 0.25 0.35 0.25 0.12 18 force @a[distance=..64]
particle minecraft:electric_spark ~ ~0.3 ~ 0.3 0.3 0.3 0.2 10 force @a[distance=..64]
particle minecraft:firework ~ ~0.5 ~ 0.05 0.6 0.05 0.15 8 force @a[distance=..64]
