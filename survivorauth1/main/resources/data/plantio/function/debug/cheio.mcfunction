# enche água e adubo do canteiro mais próximo
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players operation @s pl_agua = #aguamax pl_cfg
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players operation @s pl_cal = #adubo pl_cfg
