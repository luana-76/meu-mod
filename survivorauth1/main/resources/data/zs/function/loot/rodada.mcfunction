# Chamado a cada 20 s (ver segundo_global). Limpa o que já foi saqueado e tenta espalhar loot novo perto de cada jogador.
scoreboard players set #loot zs_tmp 0
# baú: marcador sem baú (quebrado) some
execute as @e[type=minecraft:marker,tag=zs_loot,tag=!zs_solto] at @s unless block ~ ~ ~ minecraft:chest run kill @s
# baú já aberto e esvaziado some junto com o marcador
execute as @e[type=minecraft:marker,tag=zs_loot,tag=!zs_solto] at @s if block ~ ~ ~ minecraft:chest unless data block ~ ~ ~ LootTable unless data block ~ ~ ~ Items[0] run function zs:loot/remover
# solto: marcador sem nenhum item por perto (pegaram ou sumiu) some
execute as @e[type=minecraft:marker,tag=zs_solto] at @s unless entity @e[type=minecraft:item,distance=..3] run kill @s
execute as @a[gamemode=!creative,gamemode=!spectator] at @s if dimension minecraft:overworld run function zs:loot/tentar
