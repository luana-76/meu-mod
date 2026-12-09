scoreboard players set @s pl_idade 0
scoreboard players set @s pl_seca 0
scoreboard players set @s pl_madu 0
scoreboard players set @s pl_resto 0
scoreboard players set @s pl_estagio 0
scoreboard players operation @s pl_ult = #agora pl_cfg
function plantio:atualizar
playsound minecraft:item.crop.plant block @a ~ ~ ~ 1 1
particle minecraft:happy_villager ~ ~0.3 ~ 0.25 0.1 0.25 0 5
