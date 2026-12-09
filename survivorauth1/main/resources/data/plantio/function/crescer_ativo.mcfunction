# só cresce enquanto há água E adubo: tempo ativo = o menor entre o tempo passado, a água, o adubo e o que falta
# a sede (#sede, em %) vem do clima: com calor a água dura menos, com frio dura mais
# água disponível convertida em segundos de crescimento = água * 100 / sede
scoreboard players operation #aguatempo pl_tmp = @s pl_agua
scoreboard players operation #aguatempo pl_tmp *= #100 pl_cfg
scoreboard players operation #aguatempo pl_tmp /= #sede pl_tmp
# sobra de água menor que um segundo de sede conta como seca
execute if score #aguatempo pl_tmp matches 0 run scoreboard players set @s pl_agua 0
scoreboard players operation #ativo pl_tmp = #delta pl_tmp
scoreboard players operation #ativo pl_tmp < #aguatempo pl_tmp
scoreboard players operation #ativo pl_tmp < @s pl_cal
scoreboard players operation #falta pl_tmp = #dur pl_cfg
scoreboard players operation #falta pl_tmp -= @s pl_idade
scoreboard players operation #ativo pl_tmp < #falta pl_tmp
scoreboard players operation @s pl_idade += #ativo pl_tmp
scoreboard players operation @s pl_cal -= #ativo pl_tmp
# gasto de água = tempo ativo * sede / 100 (o resto fracionário fica guardado em pl_resto)
scoreboard players operation #gasto pl_tmp = #ativo pl_tmp
scoreboard players operation #gasto pl_tmp *= #sede pl_tmp
scoreboard players operation #gasto pl_tmp += @s pl_resto
scoreboard players operation @s pl_resto = #gasto pl_tmp
scoreboard players operation @s pl_resto %= #100 pl_cfg
scoreboard players operation #gasto pl_tmp /= #100 pl_cfg
scoreboard players operation @s pl_agua -= #gasto pl_tmp
execute if score @s pl_agua matches ..0 run scoreboard players set @s pl_agua 0
# sem água por muito tempo a planta morre
scoreboard players operation #parado pl_tmp = #delta pl_tmp
scoreboard players operation #parado pl_tmp -= #ativo pl_tmp
execute if score @s pl_agua matches 1.. run scoreboard players set @s pl_seca 0
execute if score @s pl_agua matches 0 run scoreboard players operation @s pl_seca += #parado pl_tmp
execute if score @s pl_seca >= #seca pl_cfg run function plantio:morrer
execute unless score @s pl_estagio matches 9 run function plantio:calc_estagio
