# Sorteia qual parte do corpo foi ferida. O Minecraft não sabe onde a pancada acertou, então é por sorteio:
#   cabeça 12%, tronco 40%, braços 25%, pernas 23%.  (Queda continua ferindo só as pernas: zs:saude/ferida_perna.)
function zs:util/aleatorio
scoreboard players operation #r zs_tmp %= #100 zs_tmp
execute if score #r zs_tmp matches 0..11 run function zs:saude/ferida_cabeca
execute if score #r zs_tmp matches 12..51 run function zs:saude/ferida_tronco
execute if score #r zs_tmp matches 52..76 run function zs:saude/ferida_braco
execute if score #r zs_tmp matches 77..99 run function zs:saude/ferida_perna
