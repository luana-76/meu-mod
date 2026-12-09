# Flash de luz nas armas TacZ soltas no chao (chamado a cada segundo em segundo_global).
# Coloca um bloco de luz (nivel 15) no local da arma + explosao de particulas brilhantes.
# O mundo vive em noite/tempestade, entao o clarao aparece de longe.
# Piscada dupla: acende -> apaga (3t) -> acende (6t) -> apaga e limpa (9t).
execute as @e[type=minecraft:item,nbt={Item:{id:"tacz:modern_kinetic_gun"}}] at @s if entity @a[distance=..48] run function zs:loot/flash_um
schedule function zs:loot/flash_apagar 3t replace
schedule function zs:loot/flash_reacender 6t replace
schedule function zs:loot/flash_fim 9t replace
