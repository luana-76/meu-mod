scoreboard players operation @s pl_estagio = @s pl_idade
scoreboard players operation @s pl_estagio *= #4 pl_cfg
scoreboard players operation @s pl_estagio /= #dur pl_cfg
execute if score @s pl_estagio matches 5.. run scoreboard players set @s pl_estagio 4
