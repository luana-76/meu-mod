# deixa o fruto maduro do canteiro mais próximo a ~10 s de estragar
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players operation @s pl_madu = #estraga pl_cfg
execute as @n[type=minecraft:interaction,tag=pl_planta] run scoreboard players remove @s pl_madu 10
