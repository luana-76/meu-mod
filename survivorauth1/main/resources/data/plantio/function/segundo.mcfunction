function plantio:agora
function plantio:clima
scoreboard players set #t pl_cfg 0
execute as @e[type=minecraft:interaction,tag=pl_planta] at @s run function plantio:crescer
