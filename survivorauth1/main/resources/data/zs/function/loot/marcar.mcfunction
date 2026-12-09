# Marca o loot solto no chão com a cor do feixe (chamado 1x por segundo em segundo_global).
# Ouro = armas TacZ | Azul = munição TacZ | Verde = itens médicos (curativo e tala).
tag @e[type=minecraft:item,tag=!zs_bg_ouro,nbt={Item:{id:"tacz:modern_kinetic_gun"}}] add zs_bg_ouro
tag @e[type=minecraft:item,tag=!zs_bg_azul,nbt={Item:{id:"tacz:ammo"}}] add zs_bg_azul
tag @e[type=minecraft:item,tag=!zs_bg_verde,nbt={Item:{id:"minecraft:carrot_on_a_stick",components:{"minecraft:custom_data":{zs_curativo:1b}}}}] add zs_bg_verde
tag @e[type=minecraft:item,tag=!zs_bg_verde,nbt={Item:{id:"minecraft:warped_fungus_on_a_stick"}}] add zs_bg_verde
