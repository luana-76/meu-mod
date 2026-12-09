# executa como o canteiro; o jogador que clicou é @a[tag=pl_ator]
execute if items entity @a[tag=pl_ator,limit=1] weapon.mainhand minecraft:bone_meal run return run function plantio:adubar
execute if items entity @a[tag=pl_ator,limit=1] weapon.mainhand minecraft:potion[minecraft:potion_contents={potion:"minecraft:water"}] run return run function plantio:regar_garrafa
execute if items entity @a[tag=pl_ator,limit=1] weapon.mainhand minecraft:water_bucket run return run function plantio:regar_balde
execute if score @s pl_estagio matches 5 run return run function plantio:limpar_podre
execute if score @s pl_estagio matches 9 run return run function plantio:limpar
execute if score @s pl_tipo matches 1.. if score @s pl_estagio matches 4 run return run function plantio:colher
execute if score @s pl_tipo matches 0 run return run function plantio:tentar_plantar
function plantio:status
