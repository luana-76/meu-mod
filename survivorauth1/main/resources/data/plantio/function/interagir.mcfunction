# quem clicou: pega o UUID guardado na entidade de interação
data modify storage plantio:tmp ctx set value {}
data modify storage plantio:tmp ctx.u set from entity @s interaction.player
data remove entity @s interaction
function plantio:marcar_ator with storage plantio:tmp ctx
execute if entity @a[tag=pl_ator] run function plantio:direito
tag @a remove pl_ator
