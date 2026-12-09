execute as @a at @s if score @s pl_hw matches 1.. run function plantio:enxada
execute as @a at @s if score @s pl_hs matches 1.. run function plantio:enxada
execute as @a at @s if score @s pl_hi matches 1.. run function plantio:enxada
execute as @a at @s if score @s pl_hg matches 1.. run function plantio:enxada
execute as @a at @s if score @s pl_hd matches 1.. run function plantio:enxada
execute as @a at @s if score @s pl_hn matches 1.. run function plantio:enxada
execute as @e[type=minecraft:interaction,tag=pl_planta] at @s if data entity @s interaction run function plantio:interagir
execute as @e[type=minecraft:interaction,tag=pl_planta] at @s if data entity @s attack run function plantio:atacar
scoreboard players add #t pl_cfg 1
execute if score #t pl_cfg matches 20.. run function plantio:segundo
