execute if score @s pl_tipo matches 1.. unless score @s pl_estagio matches 5.. run function plantio:calc_estagio
scoreboard players operation @s pl_cod = @s pl_tipo
scoreboard players operation @s pl_cod *= #10 pl_cfg
scoreboard players operation @s pl_cod += @s pl_estagio
execute unless score @s pl_cod = @s pl_vis run function plantio:visual
