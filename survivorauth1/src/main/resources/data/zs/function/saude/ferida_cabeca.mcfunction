# Cabeça: concussão por 60 s (tontura, visão escura rápida e fraqueza).
scoreboard players set @s zs_cabeca 60
effect give @s minecraft:nausea 10 0 true
effect give @s minecraft:blindness 3 0 true
effect give @s minecraft:weakness 60 0 true
playsound minecraft:entity.player.hurt player @s ~ ~ ~ 1 0.5
tellraw @s [{"text":"\uE002","font":"zs:icones","color":"red"},{"text":" "},{"text":"Você levou um golpe na cabeça. Está tonto.","color":"gray"}]
function zs:hud
