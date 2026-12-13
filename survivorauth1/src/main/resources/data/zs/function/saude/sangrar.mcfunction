# Sangramento contínuo: NÃO acaba sozinho. Só para quando o jogador usa um curativo (zs:saude/curar zera zs_sangue)
# ou morre/renasce (zs:reset). Roda 1x por segundo enquanto zs_sangue >= 1.
damage @s 1 minecraft:generic
# mantém o ícone do efeito 'Sangramento' (curar.mcfunction apaga o efeito ao estancar)
effect give @s minecraft:dolphins_grace 5 0 true
