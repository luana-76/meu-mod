scoreboard players reset @s pl_hw
scoreboard players reset @s pl_hs
scoreboard players reset @s pl_hi
scoreboard players reset @s pl_hg
scoreboard players reset @s pl_hd
scoreboard players reset @s pl_hn
# procura o bloco que o jogador está olhando (alcance ~5,5 blocos)
scoreboard players set #r pl_tmp 0
execute anchored eyes positioned ^ ^ ^ run function plantio:ray
