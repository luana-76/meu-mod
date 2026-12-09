execute if score #estacao pl_cfg matches 0 run data modify storage plantio:tmp est set value "Primavera"
execute if score #estacao pl_cfg matches 1 run data modify storage plantio:tmp est set value "Verão"
execute if score #estacao pl_cfg matches 2 run data modify storage plantio:tmp est set value "Outono"
execute if score #estacao pl_cfg matches 3 run data modify storage plantio:tmp est set value "Inverno"
