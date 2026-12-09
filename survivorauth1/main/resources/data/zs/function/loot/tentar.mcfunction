# Por jogador: se já há 10 baús num raio de 96 blocos, não cria mais
execute store result score #lc zs_tmp if entity @e[type=minecraft:marker,tag=zs_loot,distance=..96]
execute if score #lc zs_tmp matches 10.. run return 0
summon minecraft:marker ~ ~ ~ {Tags:["zs_loot","zs_loot_novo"]}
# sorteia um ponto na superfície até 70 blocos do jogador
spreadplayers ~ ~ 1 70 false @e[type=minecraft:marker,tag=zs_loot_novo,limit=1]
execute as @e[type=minecraft:marker,tag=zs_loot_novo] at @s run function zs:loot/colocar
