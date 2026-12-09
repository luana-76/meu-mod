scoreboard players set @s pl_tipo 2
function plantio:plantar_comum
execute unless entity @a[tag=pl_ator,gamemode=creative] run clear @a[tag=pl_ator] minecraft:carrot 1
tellraw @a[tag=pl_ator] [{"text":"Você plantou ","color":"green"},{"text":"cenoura","color":"yellow"},{"text":". Mantenha o canteiro com água e adubo.","color":"green"}]
