execute if score @s pl_tipo matches 1 run loot give @a[tag=pl_ator] loot plantio:colheita/batata
execute if score @s pl_tipo matches 2 run loot give @a[tag=pl_ator] loot plantio:colheita/cenoura
execute if score @s pl_tipo matches 3 run loot give @a[tag=pl_ator] loot plantio:colheita/trigo
execute if score @s pl_tipo matches 4 run loot give @a[tag=pl_ator] loot plantio:colheita/beterraba
execute if score @s pl_tipo matches 5 run loot give @a[tag=pl_ator] loot plantio:colheita/abobora
execute if score @s pl_tipo matches 6 run loot give @a[tag=pl_ator] loot plantio:colheita/melancia
playsound minecraft:block.crop.break block @a ~ ~ ~ 1 1
particle minecraft:happy_villager ~ ~0.5 ~ 0.3 0.3 0.3 0 8
tellraw @a[tag=pl_ator] [{"text":"Colheita feita! ","color":"gold"},{"text":"O canteiro está livre para plantar de novo.","color":"gray"}]
execute if score @s pl_madu >= #passando pl_cfg run tellraw @a[tag=pl_ator] [{"text":"Colhida em cima da hora: ","color":"yellow"},{"text":"mais um pouco e o fruto apodrecia.","color":"gray"}]
scoreboard players set @s pl_tipo 0
scoreboard players set @s pl_madu 0
scoreboard players set @s pl_resto 0
scoreboard players set @s pl_idade 0
scoreboard players set @s pl_seca 0
scoreboard players set @s pl_estagio 0
function plantio:atualizar
