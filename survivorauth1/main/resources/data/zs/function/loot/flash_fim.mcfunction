# Remove qualquer luz restante e apaga os marcadores
execute as @e[type=minecraft:marker,tag=zs_flash] at @s if block ~ ~ ~ minecraft:light run setblock ~ ~ ~ minecraft:air
kill @e[type=minecraft:marker,tag=zs_flash]
