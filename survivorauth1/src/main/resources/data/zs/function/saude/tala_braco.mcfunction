scoreboard players set @s zs_braco 0
clear @s minecraft:warped_fungus_on_a_stick[minecraft:custom_data~{zs_item:"tala"}] 1
effect clear @s minecraft:mining_fatigue
playsound minecraft:item.armor.equip_leather player @s ~ ~ ~ 1 0.8
tellraw @s [{"text":"\uE007","font":"zs:icones","color":"green"},{"text":" "},{"text":"Você imobilizou o braço.","color":"gray"}]
function zs:hud
