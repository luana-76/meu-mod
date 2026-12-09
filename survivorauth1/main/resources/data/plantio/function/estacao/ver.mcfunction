function plantio:nome_estacao
tellraw @s [{"text":"Estação: ","color":"gray"},{"nbt":"est","storage":"plantio:tmp","color":"yellow"},{"text":"  sede base ","color":"gray"},{"score":{"name":"#sede_est","objective":"pl_tmp"},"color":"aqua"},{"text":"%","color":"aqua"}]
execute if score #estmanual pl_cfg matches 0..3 run tellraw @s [{"text":"Modo manual. Volte ao automático com /function plantio:estacao/auto","color":"gold"}]
execute unless score #estmanual pl_cfg matches 0..3 run tellraw @s [{"text":"Modo automático (muda com os dias do mundo).","color":"gray"}]
