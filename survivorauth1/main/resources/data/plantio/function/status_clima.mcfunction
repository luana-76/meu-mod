function plantio:sede
function plantio:nome_estacao
tellraw @a[tag=pl_ator] [{"text":"Clima: ","color":"gray"},{"nbt":"est","storage":"plantio:tmp","color":"yellow"},{"text":"  sede da planta ","color":"gray"},{"score":{"name":"#sede","objective":"pl_tmp"},"color":"aqua"},{"text":"%","color":"aqua"}]
execute if predicate plantio:bioma_quente run tellraw @a[tag=pl_ator] [{"text":"Bioma quente: a planta bebe mais e o fruto estraga mais rápido.","color":"gold"}]
execute if predicate plantio:bioma_frio run tellraw @a[tag=pl_ator] [{"text":"Bioma frio: a planta bebe menos e o fruto demora a estragar.","color":"aqua"}]
