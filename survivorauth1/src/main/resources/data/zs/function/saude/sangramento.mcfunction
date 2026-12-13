execute if score @s zs_sangue matches 1.. run function zs:saude/sangrar
execute if score @s zs_perna matches 1.. run scoreboard players remove @s zs_perna 1
execute if score @s zs_braco matches 1.. run function zs:saude/braco_tick
execute if score @s zs_cabeca matches 1.. run scoreboard players remove @s zs_cabeca 1
scoreboard players enable @s zs_corpo
