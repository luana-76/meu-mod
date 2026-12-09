# a cor da terra mostra se há água
execute if score @s pl_agua matches 1.. unless block ~ ~-1 ~ minecraft:farmland[moisture=7] run setblock ~ ~-1 ~ minecraft:farmland[moisture=7]
execute if score @s pl_agua matches 0 unless block ~ ~-1 ~ minecraft:farmland[moisture=0] run setblock ~ ~-1 ~ minecraft:farmland[moisture=0]
