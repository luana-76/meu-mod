data modify storage plantio:tmp ctx set value {}
data modify storage plantio:tmp ctx.u set from entity @s attack.player
data remove entity @s attack
function plantio:marcar_ator with storage plantio:tmp ctx
# bater com uma pá desfaz o canteiro
execute if entity @a[tag=pl_ator] if items entity @a[tag=pl_ator,limit=1] weapon.mainhand #minecraft:shovels run function plantio:desfazer
tag @a remove pl_ator
