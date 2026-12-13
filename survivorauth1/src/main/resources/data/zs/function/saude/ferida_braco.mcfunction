# Braço quebrado: mineração lenta e ataques fracos até imobilizar com uma tala (zs:saude/usar_tala).
scoreboard players set @s zs_braco 1
playsound minecraft:entity.player.hurt player @s ~ ~ ~ 1 0.6
tellraw @s [{"text":"\uE005","font":"zs:icones","color":"gold"},{"text":" "},{"text":"Seu braço está quebrado. Use uma tala.","color":"gray"}]
function zs:hud
