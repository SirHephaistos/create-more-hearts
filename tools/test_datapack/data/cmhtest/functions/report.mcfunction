tellraw @a [{"text":"CMHTEST report hearts="},{"nbt":"CreateMoreHearts","entity":"@s"},{"text":" health="},{"nbt":"Health","entity":"@s"},{"text":" heldslot="},{"nbt":"SelectedItemSlot","entity":"@s"},{"text":" inv="},{"nbt":"Inventory","entity":"@s"}]
execute store result score @s cmh_mh run attribute @s minecraft:generic.max_health get
tellraw @a [{"text":"CMHTEST maxhealth="},{"score":{"name":"@s","objective":"cmh_mh"}}]
