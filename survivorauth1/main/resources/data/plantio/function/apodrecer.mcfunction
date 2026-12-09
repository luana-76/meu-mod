# fruto maduro que ninguém colheu: o relógio de estrago anda mais rápido no calor (#sede, em %)
scoreboard players operation #acum pl_tmp = #delta pl_tmp
scoreboard players operation #acum pl_tmp *= #sede pl_tmp
scoreboard players operation #acum pl_tmp += @s pl_resto
scoreboard players operation @s pl_resto = #acum pl_tmp
scoreboard players operation @s pl_resto %= #100 pl_cfg
scoreboard players operation #acum pl_tmp /= #100 pl_cfg
scoreboard players operation @s pl_madu += #acum pl_tmp
# passou da metade do prazo: esporos no ar avisam que está estragando
execute if score @s pl_madu >= #passando pl_cfg run particle minecraft:mycelium ~ ~0.4 ~ 0.25 0.2 0.25 0 3
execute if score @s pl_madu >= #estraga pl_cfg run function plantio:estragar
