scoreboard players operation @s pl_agua += #garrafa pl_cfg
scoreboard players operation @s pl_agua < #aguamax pl_cfg
execute unless entity @a[tag=pl_ator,gamemode=creative] run item replace entity @a[tag=pl_ator] weapon.mainhand with minecraft:glass_bottle
function plantio:terra
playsound minecraft:item.bottle.empty block @a ~ ~ ~ 1 1
particle minecraft:splash ~ ~0.3 ~ 0.3 0.1 0.3 0 12
tellraw @a[tag=pl_ator] [{"text":"Você regou o canteiro.","color":"aqua"}]
