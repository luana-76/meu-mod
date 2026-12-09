# tempo desde a última vez que este canteiro foi processado (cobre chunk descarregado / servidor desligado)
scoreboard players operation #delta pl_tmp = #agora pl_cfg
scoreboard players operation #delta pl_tmp -= @s pl_ult
scoreboard players operation @s pl_ult = #agora pl_cfg
execute if score #delta pl_tmp matches ..-1 run scoreboard players set #delta pl_tmp 0
# se a terra foi destruída, o canteiro some; terra comum volta a ser arada
execute unless block ~ ~-1 ~ #plantio:solo run return run function plantio:remover
execute if block ~ ~-1 ~ minecraft:dirt run setblock ~ ~-1 ~ minecraft:farmland[moisture=0]
# chuva rega canteiros a céu aberto
execute if predicate plantio:chuva_aberta run scoreboard players add @s pl_agua 3
scoreboard players operation @s pl_agua < #aguamax pl_cfg
# canteiros de versões antigas ainda não têm os contadores novos
execute unless score @s pl_madu matches 0.. run scoreboard players set @s pl_madu 0
execute unless score @s pl_resto matches 0.. run scoreboard players set @s pl_resto 0
# sede da planta neste lugar (estação + bioma)
function plantio:sede
# fruto maduro não colhido estraga (antes do crescimento, para não contar o mesmo tempo duas vezes)
execute if score @s pl_tipo matches 1.. if score @s pl_estagio matches 4 run function plantio:apodrecer
# crescimento
execute if score @s pl_tipo matches 1.. if score @s pl_estagio matches ..3 run function plantio:crescer_ativo
function plantio:atualizar
function plantio:terra
