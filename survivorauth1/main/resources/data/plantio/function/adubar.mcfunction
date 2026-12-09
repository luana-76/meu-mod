scoreboard players operation @s pl_cal += #adubo pl_cfg
scoreboard players operation @s pl_cal < #adubomax pl_cfg
execute unless entity @a[tag=pl_ator,gamemode=creative] run clear @a[tag=pl_ator] minecraft:bone_meal 1
playsound minecraft:item.bone_meal.use block @a ~ ~ ~ 1 1
particle minecraft:happy_villager ~ ~0.3 ~ 0.3 0.2 0.3 0 6
tellraw @a[tag=pl_ator] [{"text":"Canteiro adubado.","color":"green"}]
