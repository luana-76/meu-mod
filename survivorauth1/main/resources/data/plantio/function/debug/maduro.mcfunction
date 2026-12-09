# deixa a planta do canteiro mais próximo a ~10 s de amadurecer
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players operation @s pl_agua = #aguamax pl_cfg
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players operation @s pl_cal = #adubo pl_cfg
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players operation @s pl_idade = #dur pl_cfg
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players remove @s pl_idade 10
