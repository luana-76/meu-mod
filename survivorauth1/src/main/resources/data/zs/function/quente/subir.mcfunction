# Soma a exposição ao calor (em quartos de ponto, zs_tmp) ao acumulador zs_qq; cada 4 quartos viram +1 de calor.
# Mesma ideia de zs:frio/subir.
scoreboard players operation @s zs_qq += @s zs_tmp
scoreboard players operation @s zs_tmp = @s zs_qq
scoreboard players operation @s zs_tmp /= #4 zs_tmp
scoreboard players operation @s zs_quente += @s zs_tmp
scoreboard players operation @s zs_qq %= #4 zs_tmp
