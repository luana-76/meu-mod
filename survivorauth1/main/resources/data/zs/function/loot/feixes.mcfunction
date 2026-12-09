# Desenha os feixes verticais de luz dos itens marcados (chamado a cada 3 ticks em tick).
# So desenha quando ha jogador a ate 64 blocos.
execute as @e[type=minecraft:item,tag=zs_bg_ouro] at @s if entity @a[distance=..64] run function zs:loot/feixe/ouro
execute as @e[type=minecraft:item,tag=zs_bg_azul] at @s if entity @a[distance=..64] run function zs:loot/feixe/azul
execute as @e[type=minecraft:item,tag=zs_bg_verde] at @s if entity @a[distance=..64] run function zs:loot/feixe/verde
