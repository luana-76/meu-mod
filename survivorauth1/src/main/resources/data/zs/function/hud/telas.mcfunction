# HUD estilo DayZ: fileira fixa de ícones (fonte zs:icones, textura hud.png), 5 níveis por ícone.
# As cores já vêm desenhadas no PNG: ícones de sede/fome/temperatura usam texto branco. Sangramento e infecção são brancos e tingidos aqui.
scoreboard players operation @s zs_tmp = @s zs_frio
execute if score @s zs_sede matches 101.. run scoreboard players set @s zs_sede 100
data modify storage zs:hud sd set value ""
data modify storage zs:hud tp set value ""
data modify storage zs:hud fm set value ""
data modify storage zs:hud sg0 set value ""
data modify storage zs:hud sg3 set value ""
data modify storage zs:hud if0 set value ""
data modify storage zs:hud if3 set value ""
data modify storage zs:hud if4 set value ""
execute if score @s zs_sede matches 50.. run data modify storage zs:hud sd set value ""
execute if score @s zs_sede matches 30..49 run data modify storage zs:hud sd set value ""
execute if score @s zs_sede matches 15..29 run data modify storage zs:hud sd set value ""
execute if score @s zs_sede matches 5..14 run data modify storage zs:hud sd set value ""
execute if score @s zs_sede matches ..4 run data modify storage zs:hud sd set value ""
execute if score @s zs_frio >= @s zs_quente if score @s zs_frio matches ..90 run data modify storage zs:hud tp set value ""
execute if score @s zs_frio >= @s zs_quente if score @s zs_frio matches 91..240 run data modify storage zs:hud tp set value ""
execute if score @s zs_frio >= @s zs_quente if score @s zs_frio matches 241.. run data modify storage zs:hud tp set value ""
execute if score @s zs_quente > @s zs_frio if score @s zs_quente matches ..90 run data modify storage zs:hud tp set value ""
execute if score @s zs_quente > @s zs_frio if score @s zs_quente matches 91..240 run data modify storage zs:hud tp set value ""
execute if score @s zs_quente > @s zs_frio if score @s zs_quente matches 241.. run data modify storage zs:hud tp set value ""
execute unless score @s zs_sangue matches 1.. run data modify storage zs:hud sg0 set value ""
execute if score @s zs_sangue matches 1.. run data modify storage zs:hud sg3 set value ""
execute if score @s zs_infec matches 1..59 run data modify storage zs:hud if0 set value ""
execute if score @s zs_infec matches 60..179 run data modify storage zs:hud if4 set value ""
execute if score @s zs_infec matches 180.. run data modify storage zs:hud if3 set value ""
execute if score @s zs_fome matches 14.. run data modify storage zs:hud fm set value ""
execute if score @s zs_fome matches 8..13 run data modify storage zs:hud fm set value ""
execute if score @s zs_fome matches 4..7 run data modify storage zs:hud fm set value ""
execute if score @s zs_fome matches 1..3 run data modify storage zs:hud fm set value ""
execute if score @s zs_fome matches ..0 run data modify storage zs:hud fm set value ""
# GRUPO DA ESQUERDA (da esquerda p/ direita): cabeça, tronco, braço, perna, infectado, molhado, depois a tira "|" e os 4 ícones fixos.
# Cada ícone só aparece quando ativo: cabeça zs_cabeca >= 1 (concussão, 60 s), tronco zs_tronco >= 1 (ferida aberta até curativo),
# braço zs_braco >= 1 (quebrado até tala), perna zs_perna >= 1 (machucada), infectado zs_infec >= 1, molhado zs_molhado >= 1.
# A tira "|" só aparece se houver pelo menos um deles. Os espaços (g1..g5) só entram ENTRE ícones ativos.
# #c = largura em pixels da fileira (60 = 4 ícones fixos + 3 espaços + 8 de margem; ícone = 10; espaço = 4; tira com espaços = 11)
# Montagem da direita p/ esquerda: #p = 1 quando já há um ícone ativo à direita (então o ícone atual ganha um espaço depois dele).
data modify storage zs:hud hc set value ""
data modify storage zs:hud ht set value ""
data modify storage zs:hud hb set value ""
data modify storage zs:hud hp set value ""
data modify storage zs:hud wt set value ""
data modify storage zs:hud g1 set value ""
data modify storage zs:hud g2 set value ""
data modify storage zs:hud g3 set value ""
data modify storage zs:hud g4 set value ""
data modify storage zs:hud g5 set value ""
data modify storage zs:hud sa set value ""
data modify storage zs:hud sb set value ""
scoreboard players set #c zs_tmp 60
scoreboard players set #l zs_tmp 0
scoreboard players set #p zs_tmp 0
execute if score @s zs_molhado matches 1.. run data modify storage zs:hud wt set value "\ue254"
execute if score @s zs_molhado matches 1.. run scoreboard players add #c zs_tmp 10
execute if score @s zs_molhado matches 1.. run scoreboard players set #l zs_tmp 1
execute if score @s zs_molhado matches 1.. run scoreboard players set #p zs_tmp 1
execute if score @s zs_infec matches 1.. if score #p zs_tmp matches 1 run data modify storage zs:hud g5 set value " "
execute if score @s zs_infec matches 1.. if score #p zs_tmp matches 1 run scoreboard players add #c zs_tmp 4
execute if score @s zs_infec matches 1.. run scoreboard players add #c zs_tmp 10
execute if score @s zs_infec matches 1.. run scoreboard players set #l zs_tmp 1
execute if score @s zs_infec matches 1.. run scoreboard players set #p zs_tmp 1
execute if score @s zs_perna matches 1.. if score #p zs_tmp matches 1 run data modify storage zs:hud g4 set value " "
execute if score @s zs_perna matches 1.. if score #p zs_tmp matches 1 run scoreboard players add #c zs_tmp 4
execute if score @s zs_perna matches 1.. run data modify storage zs:hud hp set value "\ue273"
execute if score @s zs_perna matches 1.. run scoreboard players add #c zs_tmp 10
execute if score @s zs_perna matches 1.. run scoreboard players set #l zs_tmp 1
execute if score @s zs_perna matches 1.. run scoreboard players set #p zs_tmp 1
execute if score @s zs_braco matches 1.. if score #p zs_tmp matches 1 run data modify storage zs:hud g3 set value " "
execute if score @s zs_braco matches 1.. if score #p zs_tmp matches 1 run scoreboard players add #c zs_tmp 4
execute if score @s zs_braco matches 1.. run data modify storage zs:hud hb set value "\ue272"
execute if score @s zs_braco matches 1.. run scoreboard players add #c zs_tmp 10
execute if score @s zs_braco matches 1.. run scoreboard players set #l zs_tmp 1
execute if score @s zs_braco matches 1.. run scoreboard players set #p zs_tmp 1
execute if score @s zs_tronco matches 1.. if score #p zs_tmp matches 1 run data modify storage zs:hud g2 set value " "
execute if score @s zs_tronco matches 1.. if score #p zs_tmp matches 1 run scoreboard players add #c zs_tmp 4
execute if score @s zs_tronco matches 1.. run data modify storage zs:hud ht set value "\ue271"
execute if score @s zs_tronco matches 1.. run scoreboard players add #c zs_tmp 10
execute if score @s zs_tronco matches 1.. run scoreboard players set #l zs_tmp 1
execute if score @s zs_tronco matches 1.. run scoreboard players set #p zs_tmp 1
execute if score @s zs_cabeca matches 1.. if score #p zs_tmp matches 1 run data modify storage zs:hud g1 set value " "
execute if score @s zs_cabeca matches 1.. if score #p zs_tmp matches 1 run scoreboard players add #c zs_tmp 4
execute if score @s zs_cabeca matches 1.. run data modify storage zs:hud hc set value "\ue270"
execute if score @s zs_cabeca matches 1.. run scoreboard players add #c zs_tmp 10
execute if score @s zs_cabeca matches 1.. run scoreboard players set #l zs_tmp 1
execute if score @s zs_cabeca matches 1.. run scoreboard players set #p zs_tmp 1
execute if score #l zs_tmp matches 1 run data modify storage zs:hud sa set value " "
execute if score #l zs_tmp matches 1 run data modify storage zs:hud sb set value "\ue264"
execute if score #l zs_tmp matches 1 run scoreboard players add #c zs_tmp 11
# --- posição: canto inferior direito. zs_lw = largura da tela em pixels de GUI (/trigger zs_larg set N); 0 usa 427 ---
execute unless score @s zs_lw matches 0.. run scoreboard players set @s zs_lw 0
scoreboard players operation #n zs_tmp = @s zs_lw
execute if score #n zs_tmp matches ..0 run scoreboard players set #n zs_tmp 427
execute if score #n zs_tmp < #c zs_tmp run scoreboard players operation #n zs_tmp = #c zs_tmp
execute if score #n zs_tmp matches 1090.. run scoreboard players set #n zs_tmp 1090
scoreboard players operation #n zs_tmp -= #c zs_tmp
scoreboard players operation #n zs_tmp /= #4 zs_tmp
data modify storage zs:hud b7 set value ""
data modify storage zs:hud b6 set value ""
data modify storage zs:hud b5 set value ""
data modify storage zs:hud b4 set value ""
data modify storage zs:hud b3 set value ""
data modify storage zs:hud b2 set value ""
data modify storage zs:hud b1 set value ""
data modify storage zs:hud b0 set value ""
execute if score #n zs_tmp matches 128.. run data modify storage zs:hud b7 set value "                                                                                                                                "
execute if score #n zs_tmp matches 128.. run scoreboard players remove #n zs_tmp 128
execute if score #n zs_tmp matches 64.. run data modify storage zs:hud b6 set value "                                                                "
execute if score #n zs_tmp matches 64.. run scoreboard players remove #n zs_tmp 64
execute if score #n zs_tmp matches 32.. run data modify storage zs:hud b5 set value "                                "
execute if score #n zs_tmp matches 32.. run scoreboard players remove #n zs_tmp 32
execute if score #n zs_tmp matches 16.. run data modify storage zs:hud b4 set value "                "
execute if score #n zs_tmp matches 16.. run scoreboard players remove #n zs_tmp 16
execute if score #n zs_tmp matches 8.. run data modify storage zs:hud b3 set value "        "
execute if score #n zs_tmp matches 8.. run scoreboard players remove #n zs_tmp 8
execute if score #n zs_tmp matches 4.. run data modify storage zs:hud b2 set value "    "
execute if score #n zs_tmp matches 4.. run scoreboard players remove #n zs_tmp 4
execute if score #n zs_tmp matches 2.. run data modify storage zs:hud b1 set value "  "
execute if score #n zs_tmp matches 2.. run scoreboard players remove #n zs_tmp 2
execute if score #n zs_tmp matches 1.. run data modify storage zs:hud b0 set value " "
execute if score #n zs_tmp matches 1.. run scoreboard players remove #n zs_tmp 1
title @s actionbar [{"text":""},{"nbt":"b7","storage":"zs:hud","font":"minecraft:default"},{"nbt":"b6","storage":"zs:hud","font":"minecraft:default"},{"nbt":"b5","storage":"zs:hud","font":"minecraft:default"},{"nbt":"b4","storage":"zs:hud","font":"minecraft:default"},{"nbt":"b3","storage":"zs:hud","font":"minecraft:default"},{"nbt":"b2","storage":"zs:hud","font":"minecraft:default"},{"nbt":"b1","storage":"zs:hud","font":"minecraft:default"},{"nbt":"b0","storage":"zs:hud","font":"minecraft:default"},{"nbt":"hc","storage":"zs:hud","font":"zs:hud_baixo","color":"#e53935"},{"nbt":"g1","storage":"zs:hud","font":"minecraft:default"},{"nbt":"ht","storage":"zs:hud","font":"zs:hud_baixo","color":"#e53935"},{"nbt":"g2","storage":"zs:hud","font":"minecraft:default"},{"nbt":"hb","storage":"zs:hud","font":"zs:hud_baixo","color":"#fb8c00"},{"nbt":"g3","storage":"zs:hud","font":"minecraft:default"},{"nbt":"hp","storage":"zs:hud","font":"zs:hud_baixo","color":"#fb8c00"},{"nbt":"g4","storage":"zs:hud","font":"minecraft:default"},{"nbt":"if0","storage":"zs:hud","font":"zs:hud_baixo","color":"#8d8d8d"},{"nbt":"if4","storage":"zs:hud","font":"zs:hud_baixo","color":"#7cb342"},{"nbt":"if3","storage":"zs:hud","font":"zs:hud_baixo","color":"#e53935"},{"nbt":"g5","storage":"zs:hud","font":"minecraft:default"},{"nbt":"wt","storage":"zs:hud","font":"zs:hud_baixo","color":"white"},{"nbt":"sa","storage":"zs:hud","font":"minecraft:default"},{"nbt":"sb","storage":"zs:hud","font":"zs:hud_baixo","color":"#9e9e9e"},{"nbt":"sa","storage":"zs:hud","font":"minecraft:default"},{"nbt":"sd","storage":"zs:hud","font":"zs:hud_baixo","color":"white"},{"text":" ","font":"minecraft:default"},{"nbt":"tp","storage":"zs:hud","font":"zs:hud_baixo","color":"white"},{"text":" ","font":"minecraft:default"},{"nbt":"sg0","storage":"zs:hud","font":"zs:hud_baixo","color":"white"},{"nbt":"sg3","storage":"zs:hud","font":"zs:hud_baixo","color":"#e53935"},{"text":" ","font":"minecraft:default"},{"nbt":"fm","storage":"zs:hud","font":"zs:hud_baixo","color":"white"}]
