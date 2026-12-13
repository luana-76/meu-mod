# /trigger zs_corpo: mostra o estado de cada parte do corpo.
scoreboard players set @s zs_corpo 0
scoreboard players enable @s zs_corpo
tellraw @s {"text":"--- Estado do corpo ---","color":"gold"}
execute if score @s zs_cabeca matches 1.. run tellraw @s [{"text":" Cabeça: ","color":"gray"},{"text":"concussão (tonto)","color":"red"}]
execute unless score @s zs_cabeca matches 1.. run tellraw @s [{"text":" Cabeça: ","color":"gray"},{"text":"ok","color":"green"}]
execute if score @s zs_sangue matches 1.. run tellraw @s [{"text":" Tronco: ","color":"gray"},{"text":"sangrando (use curativo)","color":"red"}]
execute unless score @s zs_sangue matches 1.. run tellraw @s [{"text":" Tronco: ","color":"gray"},{"text":"ok","color":"green"}]
execute if score @s zs_braco matches 1.. run tellraw @s [{"text":" Braços: ","color":"gray"},{"text":"quebrado (use tala)","color":"red"}]
execute unless score @s zs_braco matches 1.. run tellraw @s [{"text":" Braços: ","color":"gray"},{"text":"ok","color":"green"}]
execute if score @s zs_perna matches 1.. run tellraw @s [{"text":" Pernas: ","color":"gray"},{"text":"machucada (use tala)","color":"red"}]
execute unless score @s zs_perna matches 1.. run tellraw @s [{"text":" Pernas: ","color":"gray"},{"text":"ok","color":"green"}]
