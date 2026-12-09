# estação automática pelo dia do mundo: 0 primavera, 1 verão, 2 outono, 3 inverno
execute store result score #dia pl_tmp run time query day
scoreboard players operation #dia pl_tmp /= #diasest pl_cfg
scoreboard players operation #dia pl_tmp %= #4 pl_cfg
scoreboard players operation #estacao pl_cfg = #dia pl_tmp
