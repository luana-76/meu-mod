# Roda no marcador: solta o loot direto no chão. O marcador fica de olho nos itens (limite de baús/loot por jogador).
tag @s add zs_solto
loot spawn ~ ~ ~ loot zs:chests/municao
# item solto dura ~30 min em vez dos 5 padrão (Age negativo atrasa o despawn)
execute as @e[type=minecraft:item,distance=..2,nbt={Age:0s}] run data modify entity @s Age set value -30000s
