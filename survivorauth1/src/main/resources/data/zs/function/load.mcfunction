# Zumbi Survival: criação dos placares
scoreboard objectives add zs_sede dummy
scoreboard objectives add zs_sedet dummy
scoreboard objectives add zs_frio dummy
scoreboard objectives add zs_calor dummy
scoreboard objectives add zs_fq dummy
scoreboard objectives add zs_fd dummy
scoreboard objectives add zs_sangue dummy
scoreboard objectives add zs_tmp dummy
scoreboard objectives add zs_n1 dummy
scoreboard objectives add zs_n2 dummy
scoreboard objectives add zs_tick dummy
scoreboard objectives add zs_morte deathCount
scoreboard objectives add zs_usou minecraft.used:minecraft.carrot_on_a_stick
scoreboard objectives add zs_infec dummy
scoreboard objectives add zs_horda dummy
scoreboard objectives add zs_ip dummy
scoreboard objectives add zs_hr dummy
scoreboard objectives add zs_perna dummy
scoreboard objectives add zs_hp health
scoreboard objectives add zs_quente dummy
scoreboard objectives add zs_rad dummy
scoreboard objectives add zs_fome food
scoreboard objectives add zs_quebra dummy
scoreboard players set #2 zs_tmp 2
scoreboard players set #3 zs_tmp 3
scoreboard players set #10 zs_tmp 10
scoreboard players set #60 zs_tmp 60
scoreboard players set #30 zs_tmp 30
scoreboard players set #100 zs_tmp 100
# funções estilo DayZ (gen/gerar_dayz.py)
scoreboard objectives add zs_molhado dummy
scoreboard objectives add zs_doenca dummy
scoreboard objectives add zs_desm dummy
scoreboard objectives add zs_morf dummy
scoreboard objectives add zs_resp dummy
scoreboard objectives add zs_tala minecraft.used:minecraft.warped_fungus_on_a_stick
scoreboard objectives add zs_corr minecraft.custom:minecraft.sprint_one_cm
gamerule keepInventory false
scoreboard objectives add zs_larg trigger
scoreboard objectives add zs_lw dummy
# roupas de clima (zs:clima/roupas, zs:quente/subir)
scoreboard objectives add zs_rfrio dummy
# ferimentos por parte do corpo (zs:saude/ferida_parte) e /trigger zs_corpo
scoreboard objectives add zs_braco dummy
scoreboard objectives add zs_cabeca dummy
scoreboard objectives add zs_tronco dummy
scoreboard objectives add zs_corpo trigger
scoreboard objectives add zs_rquente dummy
scoreboard objectives add zs_qq dummy
scoreboard players set #4 zs_tmp 4

# estação do ano (publicada pelo mod: com.survivorauth.season.SeasonBridge): 0 primavera, 1 verão, 2 outono, 3 inverno
scoreboard objectives add zs_estacao dummy

# Ciclo normal de dia e noite e de clima (a noite permanente, zs:clima/ativar, não roda mais no load).
# Estas gamerules ficam gravadas no mundo, então religá-las aqui também destrava mundos que já estavam em noite permanente.
gamerule doDaylightCycle true
gamerule doWeatherCycle true

# Limite do mapa: 50.000 x 50.000 blocos, centrado em 0 0 (vai de -25000 a 25000 em X e Z).
# Roda a cada carregamento; para mudar o tamanho depois, edite o número aqui (ou apague estas duas linhas e use /worldborder).
worldborder center 0 0
worldborder set 50000
