# Indicador visual para armas TacZ que estao no chao.
# O brilho em particulas ajuda a localizar o item sem revelar baus ou loot dentro de inventarios.
execute as @e[type=minecraft:item,nbt={Item:{id:"tacz:modern_kinetic_gun"}}] at @s run particle minecraft:end_rod ~ ~0.22 ~ 0.12 0.18 0.12 0.01 4 force @a[distance=..32]
execute as @e[type=minecraft:item,nbt={Item:{id:"tacz:modern_kinetic_gun"}}] at @s run particle minecraft:electric_spark ~ ~0.18 ~ 0.16 0.12 0.16 0.01 3 force @a[distance=..32]

# Indicador visual diferente para municao TacZ no chao.
execute as @e[type=minecraft:item,nbt={Item:{id:"tacz:ammo"}}] at @s run particle minecraft:happy_villager ~ ~0.22 ~ 0.14 0.16 0.14 0.01 4 force @a[distance=..32]
