# Pancada média (4 a 7,99 de dano, sem queda): 35% de chance de ferir uma parte do corpo.
advancement revoke @s only zs:ferida_leve
function zs:util/aleatorio
scoreboard players operation #r zs_tmp %= #100 zs_tmp
execute if score #r zs_tmp matches ..34 run function zs:saude/ferida_parte
