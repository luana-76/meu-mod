setblock ~ ~-1 ~ minecraft:dirt
playsound minecraft:block.gravel.break block @a ~ ~ ~ 1 1
tellraw @a[tag=pl_ator] [{"text":"Você desfez o canteiro.","color":"gray"}]
function plantio:remover
