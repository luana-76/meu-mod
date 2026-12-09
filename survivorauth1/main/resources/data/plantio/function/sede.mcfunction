scoreboard players operation #sede pl_tmp = #sede_est pl_tmp
execute if predicate plantio:bioma_quente run scoreboard players operation #sede pl_tmp += #sede_quente pl_cfg
execute if predicate plantio:bioma_frio run scoreboard players operation #sede pl_tmp += #sede_frio pl_cfg
scoreboard players operation #sede pl_tmp > #sede_min pl_cfg
