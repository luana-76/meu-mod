scoreboard objectives add pl_cfg dummy
scoreboard objectives add pl_tmp dummy
scoreboard objectives add pl_tipo dummy
scoreboard objectives add pl_idade dummy
scoreboard objectives add pl_agua dummy
scoreboard objectives add pl_cal dummy
scoreboard objectives add pl_seca dummy
scoreboard objectives add pl_estagio dummy
scoreboard objectives add pl_ult dummy
scoreboard objectives add pl_cod dummy
scoreboard objectives add pl_vis dummy
scoreboard objectives add pl_madu dummy
scoreboard objectives add pl_resto dummy
scoreboard objectives add pl_hw minecraft.used:minecraft.wooden_hoe
scoreboard objectives add pl_hs minecraft.used:minecraft.stone_hoe
scoreboard objectives add pl_hi minecraft.used:minecraft.iron_hoe
scoreboard objectives add pl_hg minecraft.used:minecraft.golden_hoe
scoreboard objectives add pl_hd minecraft.used:minecraft.diamond_hoe
scoreboard objectives add pl_hn minecraft.used:minecraft.netherite_hoe
# ---- ajustes (em segundos de jogo) ----
# tempo de crescimento até a colheita, com água e adubo: 15 min
scoreboard players set #dur pl_cfg 900
# tempo sem água até a planta morrer: 10 min
scoreboard players set #seca pl_cfg 600
# água máxima do canteiro (800 = 100%)
scoreboard players set #aguamax pl_cfg 800
# água que uma garrafa dá (o balde enche tudo)
scoreboard players set #garrafa pl_cfg 400
# adubo que uma farinha de osso dá (900 = uma colheita) e o máximo acumulado
scoreboard players set #adubo pl_cfg 900
scoreboard players set #adubomax pl_cfg 1800
# constantes
scoreboard players set #4 pl_cfg 4
scoreboard players set #10 pl_cfg 10
scoreboard players set #20 pl_cfg 20
scoreboard players set #100 pl_cfg 100
scoreboard players set #t pl_cfg 0
# ---- clima: sede da planta em % (100 = normal) ----
# dias do mundo por estação (24 = igual ao Serene Seasons padrão: 8 dias x 3 subestações)
scoreboard players set #diasest pl_cfg 24
scoreboard players set #sede_pri pl_cfg 100
scoreboard players set #sede_ver pl_cfg 140
scoreboard players set #sede_out pl_cfg 90
scoreboard players set #sede_inv pl_cfg 70
# bioma quente soma, bioma frio subtrai (pontos percentuais)
scoreboard players set #sede_quente pl_cfg 50
scoreboard players set #sede_frio pl_cfg -30
# piso da sede (%)
scoreboard players set #sede_min pl_cfg 25
# estação manual: -1 = automática (não zera ao dar /reload)
execute unless score #estmanual pl_cfg matches -1..3 run scoreboard players set #estmanual pl_cfg -1
# ---- fruto maduro estragando (segundos, a 100% de temperatura) ----
# tempo até o fruto não colhido apodrecer: 10 min
scoreboard players set #estraga pl_cfg 600
# a partir daqui já aparecem esporos avisando: 5 min
scoreboard players set #passando pl_cfg 300
function plantio:agora
function plantio:clima
