# executa como o jogador, na posição do canteiro (centro, em cima da terra arada)
summon minecraft:interaction ~ ~ ~ {Tags:["pl_planta","pl_novo"],width:0.9f,height:1.0f,response:1b}
summon minecraft:block_display ~ ~ ~ {Tags:["pl_vis"],block_state:{Name:"minecraft:air"},transformation:{translation:[-0.5f,0f,-0.5f],left_rotation:[0f,0f,0f,1f],scale:[1f,1f,1f],right_rotation:[0f,0f,0f,1f]}}
execute as @n[type=minecraft:interaction,tag=pl_novo] run function plantio:iniciar
playsound minecraft:item.hoe.till block @a ~ ~ ~ 1 1
tellraw @s [{"text":"Canteiro pronto. ","color":"green"},{"text":"Adube com farinha de osso, regue e plante uma semente (clique direito).","color":"gray"}]
