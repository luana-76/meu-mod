# Chamada por zs_tala (clicou com a tala). Imobiliza a perna ferida; sem perna ferida, o braço quebrado. Gasta uma tala.
scoreboard players set @s zs_tala 0
execute unless data entity @s SelectedItem.components."minecraft:custom_data"{zs_item:"tala"} run return 0
execute if score @s zs_perna matches 1.. run return run function zs:saude/tala_ok
execute if score @s zs_braco matches 1.. run return run function zs:saude/tala_braco
tellraw @s [{"text":"\uE008","font":"zs:icones","color":"gray"},{"text":" "},{"text":"Você não tem perna nem braço machucado.","color":"gray"}]
