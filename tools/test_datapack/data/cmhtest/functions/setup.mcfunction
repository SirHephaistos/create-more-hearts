tag @s add cmh_init
gamemode survival @s
effect give @s resistance 99999 255 true
effect give @s saturation 99999 0 true
scoreboard objectives add cmh_t dummy
scoreboard objectives add cmh_mh dummy
scoreboard players set @s cmh_t 0
time set 6000
morehearts reset @s
fill -6 4 -6 14 12 8 air
kill @e[type=!player]
setblock 0 4 3 create:creative_motor[facing=up]
data merge block 0 4 3 {ScrollValue:64}
setblock 0 5 3 createmorehearts:heart_forge
data merge block 0 5 3 {Inputs:[{id:"minecraft:copper_ingot",Count:4b},{id:"minecraft:apple",Count:1b},{id:"minecraft:redstone",Count:2b}]}
setblock 3 4 3 create:creative_motor[facing=up]
data merge block 3 4 3 {ScrollValue:64}
setblock 3 5 3 createmorehearts:sanguine_forge
setblock 4 5 3 create:blaze_burner[blaze=kindled,facing=west]{isCreative:1b}
data merge block 3 5 3 {Inputs:[{id:"createmorehearts:golden_heart",Count:1b},{id:"create:brass_sheet",Count:4b},{id:"create:precision_mechanism",Count:1b}]}
setblock 6 4 3 create:creative_motor[facing=up]
data merge block 6 4 3 {ScrollValue:128}
setblock 6 5 3 createmorehearts:stellar_forge
setblock 7 5 3 create:blaze_burner[blaze=seething,facing=west]{isCreative:1b}
data merge block 6 5 3 {Inputs:[{id:"createmorehearts:echo_heart",Count:1b},{id:"minecraft:nether_star",Count:1b},{id:"minecraft:dragon_breath",Count:1b},{id:"create:experience_nugget",Count:8b}]}
setblock -3 5 3 createmorehearts:sanguine_forge
data merge block -3 5 3 {Inputs:[{id:"minecraft:copper_ingot",Count:4b},{id:"minecraft:apple",Count:1b},{id:"minecraft:redstone",Count:2b}]}
tp @s 3.5 5 -1.5 -90 -90
clear @s
item replace entity @s hotbar.0 with createmorehearts:iron_heart 1
item replace entity @s hotbar.1 with createmorehearts:copper_heart 3
item replace entity @s hotbar.2 with createmorehearts:broken_heart 1
item replace entity @s hotbar.3 with create:goggles 1
tellraw @a {"text":"CMHTEST setup"}
setblock 9 4 3 create:creative_motor[facing=up]
data merge block 9 4 3 {ScrollValue:256}
setblock 9 5 3 createmorehearts:heart_forge
data merge block 9 5 3 {Inputs:[{id:"createmorehearts:golden_heart",Count:1b},{id:"create:brass_sheet",Count:4b},{id:"create:precision_mechanism",Count:1b}]}
setblock 12 4 3 create:creative_motor[facing=up]
data merge block 12 4 3 {ScrollValue:256}
setblock 12 5 3 createmorehearts:sanguine_forge
data merge block 12 5 3 {Inputs:[{id:"minecraft:copper_ingot",Count:4b},{id:"minecraft:apple",Count:1b},{id:"minecraft:redstone",Count:2b}]}
