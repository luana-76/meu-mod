scoreboard players set #t zs_tick 0
execute store result score #dia zs_tmp run time query day
execute as @a[gamemode=!creative,gamemode=!spectator] at @s run function zs:segundo
# zumbis ouvem quem corre
function zs:zumbi/ouvir
# ZMB-03: zumbis perto de jogadores quebram portas e blocos fracos
execute as @e[type=#zs:zumbis,tag=zs_z] at @s run function zs:zumbi/quebrar
# baús de armas/munição espalhados pelo mapa (a cada 20 s)
scoreboard players add #loot zs_tmp 1
execute if score #loot zs_tmp matches 20.. run function zs:loot/rodada
# Marca armas, municao e itens medicos soltos para o feixe de luz colorido (desenhado em tick)
function zs:loot/marcar

# Mantem a atmosfera de tempestade ativa
function zs:clima/reaplicar
