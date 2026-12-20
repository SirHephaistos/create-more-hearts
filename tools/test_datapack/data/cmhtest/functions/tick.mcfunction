execute as @a[tag=!cmh_init] at @s run function cmhtest:setup
scoreboard players add @a[tag=cmh_init] cmh_t 1
execute as @a[tag=cmh_init,tag=!cmh_f1] if data block 0 5 3 Output[0] run function cmhtest:forge1_done
execute as @a[tag=cmh_init,tag=!cmh_f2] if data block 3 5 3 Output[0] run function cmhtest:forge2_done
execute as @a[tag=cmh_init,tag=!cmh_f3] if data block 6 5 3 Output[0] run function cmhtest:forge3_done
execute as @a[tag=cmh_init,scores={cmh_t=20}] run function cmhtest:eat1
execute as @a[tag=cmh_init,scores={cmh_t=30}] run function cmhtest:eat2
execute as @a[tag=cmh_init,scores={cmh_t=40}] run function cmhtest:eat3
execute as @a[tag=cmh_init,scores={cmh_t=50}] run function cmhtest:eat4
execute as @a[tag=cmh_init,scores={cmh_t=60}] run function cmhtest:layers
execute as @a[tag=cmh_init,scores={cmh_t=80}] run kill @s
execute as @a[tag=cmh_init,scores={cmh_t=100}] run function cmhtest:after_death
