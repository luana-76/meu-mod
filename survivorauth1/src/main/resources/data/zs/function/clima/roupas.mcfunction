# Roupas de clima do mod survivorauth (roda 1x por segundo, em segundo.mcfunction, ANTES de frio/tick e quente/tick).
# Tudo em QUARTOS de ponto por segundo (4 = 1 ponto/s), a mesma unidade do frio.
#   zs_rfrio   = quanto as roupas TIRAM da exposição ao frio
#   zs_rquente = quanto as roupas MEXEM na exposição ao calor (positivo = esquenta mais, negativo = refresca)
# Roupa de frio:  gorro 1 + casaco 3 + calças 2 + botas 2 = 8 no conjunto (frio máximo é 5, então 3 peças já seguram quase tudo).
#                 No calor elas atrapalham: gorro +1, casaco +2, calças +1, botas +1.
# Roupa de calor: chapéu 2 + túnica 3 + calças 2 + sandálias 1 = 8 no conjunto (o calor do deserto é 8, então o conjunto cancela).
# Os ids vêm de com.survivorauth.item.ClimateClothes.
scoreboard players set @s zs_rfrio 0
scoreboard players set @s zs_rquente 0

execute if items entity @s armor.head survivorauth:frio_gorro_la run scoreboard players add @s zs_rfrio 1
execute if items entity @s armor.chest survivorauth:frio_casaco_pele run scoreboard players add @s zs_rfrio 3
execute if items entity @s armor.legs survivorauth:frio_calca_forrada run scoreboard players add @s zs_rfrio 2
execute if items entity @s armor.feet survivorauth:frio_botas_neve run scoreboard players add @s zs_rfrio 2

execute if items entity @s armor.head survivorauth:frio_gorro_la run scoreboard players add @s zs_rquente 1
execute if items entity @s armor.chest survivorauth:frio_casaco_pele run scoreboard players add @s zs_rquente 2
execute if items entity @s armor.legs survivorauth:frio_calca_forrada run scoreboard players add @s zs_rquente 1
execute if items entity @s armor.feet survivorauth:frio_botas_neve run scoreboard players add @s zs_rquente 1

# Conjunto de inverno (ushanka, parca, calça e botas): mesmos valores do conjunto de frio acima
execute if items entity @s armor.head survivorauth:ushanka_inverno run scoreboard players add @s zs_rfrio 1
execute if items entity @s armor.chest survivorauth:parca_inverno run scoreboard players add @s zs_rfrio 3
execute if items entity @s armor.legs survivorauth:calca_inverno run scoreboard players add @s zs_rfrio 2
execute if items entity @s armor.feet survivorauth:botas_inverno run scoreboard players add @s zs_rfrio 2
execute if items entity @s armor.head survivorauth:ushanka_inverno run scoreboard players add @s zs_rquente 1
execute if items entity @s armor.chest survivorauth:parca_inverno run scoreboard players add @s zs_rquente 2
execute if items entity @s armor.legs survivorauth:calca_inverno run scoreboard players add @s zs_rquente 1
execute if items entity @s armor.feet survivorauth:botas_inverno run scoreboard players add @s zs_rquente 1

execute if items entity @s armor.head survivorauth:calor_chapeu_leve run scoreboard players remove @s zs_rquente 2
execute if items entity @s armor.chest survivorauth:calor_tunica_fresca run scoreboard players remove @s zs_rquente 3
execute if items entity @s armor.legs survivorauth:calor_calca_leve run scoreboard players remove @s zs_rquente 2
execute if items entity @s armor.feet survivorauth:calor_sandalias run scoreboard players remove @s zs_rquente 1
