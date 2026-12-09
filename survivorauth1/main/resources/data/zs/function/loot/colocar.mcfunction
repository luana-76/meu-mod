# Roda no marcador, já na posição sorteada
tag @s remove zs_loot_novo
# descarta se caiu colado no jogador, num bloco ocupado, em cima de árvore ou na água
execute if entity @a[distance=..20] run return run kill @s
execute unless block ~ ~ ~ minecraft:air run return run kill @s
execute if block ~ ~-1 ~ #minecraft:leaves run return run kill @s
execute if block ~ ~-1 ~ minecraft:water run return run kill @s
# Distribuicao de loot pelo Overworld:
# 20% Bau Medico, 20% Bau Militar, 20% Bau de Suprimentos (comida/agua/variados),
# 6% arsenal TacZ, 8% baus de armas, 6% municao, 12% armas soltas e 8% municao solta.
execute store result score #lr zs_tmp run random value 1..100
execute if score #lr zs_tmp matches 1..20 run function zs:loot/bau/medico
execute if score #lr zs_tmp matches 21..40 run function zs:loot/bau/militar
execute if score #lr zs_tmp matches 41..60 run function zs:loot/bau/suprimentos
execute if score #lr zs_tmp matches 61..66 run setblock ~ ~ ~ minecraft:chest{LootTable:"zs:chests/arsenal"}
execute if score #lr zs_tmp matches 67..74 run setblock ~ ~ ~ minecraft:chest{LootTable:"zs:chests/armas"}
execute if score #lr zs_tmp matches 75..80 run setblock ~ ~ ~ minecraft:chest{LootTable:"zs:chests/municao"}
execute if score #lr zs_tmp matches 81..92 run function zs:loot/solto_armas
execute if score #lr zs_tmp matches 93..100 run function zs:loot/solto_municao
