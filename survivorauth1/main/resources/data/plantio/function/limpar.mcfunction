scoreboard players set @s pl_tipo 0
scoreboard players set @s pl_idade 0
scoreboard players set @s pl_seca 0
scoreboard players set @s pl_madu 0
scoreboard players set @s pl_resto 0
scoreboard players set @s pl_estagio 0
function plantio:atualizar
playsound minecraft:block.grass.break block @a ~ ~ ~ 1 1
tellraw @a[tag=pl_ator] [{"text":"Você removeu a planta seca.","color":"gray"}]
