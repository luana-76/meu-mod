# Tronco: ferida aberta, sangra até usar um curativo (zs:saude/sangrar).
execute unless score @s zs_sangue matches 1.. run scoreboard players set @s zs_sangue 60
scoreboard players set @s zs_tronco 1
effect give @s minecraft:dolphins_grace 5 0 true
playsound minecraft:entity.player.hurt player @s ~ ~ ~ 1 0.8
tellraw @s [{"text":"\uE002","font":"zs:icones","color":"red"},{"text":" "},{"text":"Você foi ferido no tronco e está sangrando. Use um curativo.","color":"gray"}]
function zs:hud
