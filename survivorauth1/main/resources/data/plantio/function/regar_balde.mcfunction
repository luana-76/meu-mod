scoreboard players operation @s pl_agua = #aguamax pl_cfg
execute unless entity @a[tag=pl_ator,gamemode=creative] run item replace entity @a[tag=pl_ator] weapon.mainhand with minecraft:bucket
function plantio:terra
playsound minecraft:item.bucket.empty block @a ~ ~ ~ 1 1
particle minecraft:splash ~ ~0.3 ~ 0.3 0.1 0.3 0 20
tellraw @a[tag=pl_ator] [{"text":"Você encheu a terra de água.","color":"aqua"}]
