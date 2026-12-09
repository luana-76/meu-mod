loot give @a[tag=pl_ator] loot plantio:colheita/podre
scoreboard players set @s pl_tipo 0
scoreboard players set @s pl_idade 0
scoreboard players set @s pl_seca 0
scoreboard players set @s pl_madu 0
scoreboard players set @s pl_resto 0
scoreboard players set @s pl_estagio 0
function plantio:atualizar
playsound minecraft:block.grass.break block @a ~ ~ ~ 1 0.7
tellraw @a[tag=pl_ator] [{"text":"O fruto apodreceu. ","color":"dark_green"},{"text":"Você limpou o canteiro.","color":"gray"}]
