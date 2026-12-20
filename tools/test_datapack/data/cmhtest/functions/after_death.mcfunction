tellraw @a {"text":"CMHTEST after_death"}
function cmhtest:report
morehearts get @s
tp @s 3.5 6 -2.5 0 20
item replace entity @s weapon.mainhand with createmorehearts:stellar_heart 1
tellraw @a [{"text":"CMHTEST negative heart_forge_tier2_out="},{"nbt":"Output","block":"9 5 3"},{"text":" sanguine_noburner_out="},{"nbt":"Output","block":"12 5 3"}]
