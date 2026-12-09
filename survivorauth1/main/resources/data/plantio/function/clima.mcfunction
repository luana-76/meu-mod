execute if score #estmanual pl_cfg matches 0..3 run scoreboard players operation #estacao pl_cfg = #estmanual pl_cfg
execute unless score #estmanual pl_cfg matches 0..3 run function plantio:estacao/calcular
execute if score #estacao pl_cfg matches 0 run scoreboard players operation #sede_est pl_tmp = #sede_pri pl_cfg
execute if score #estacao pl_cfg matches 1 run scoreboard players operation #sede_est pl_tmp = #sede_ver pl_cfg
execute if score #estacao pl_cfg matches 2 run scoreboard players operation #sede_est pl_tmp = #sede_out pl_cfg
execute if score #estacao pl_cfg matches 3 run scoreboard players operation #sede_est pl_tmp = #sede_inv pl_cfg
