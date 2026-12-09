# Apaga so os blocos de luz do flash (mantem os marcadores para a 2a piscada)
execute as @e[type=minecraft:marker,tag=zs_flash] at @s if block ~ ~ ~ minecraft:light run setblock ~ ~ ~ minecraft:air
