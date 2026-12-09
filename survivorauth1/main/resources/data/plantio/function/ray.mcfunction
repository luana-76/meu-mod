execute unless block ~ ~ ~ #plantio:atravessavel run return run function plantio:achou
scoreboard players add #r pl_tmp 1
execute if score #r pl_tmp matches ..55 positioned ^ ^ ^0.1 run function plantio:ray
