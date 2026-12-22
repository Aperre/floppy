scoreboard players set #wet floppy.test 0
execute as @e[tag=floppy_trial] at @s if block ~ ~ ~ minecraft:water run scoreboard players add #wet floppy.test 1
execute if score #wet floppy.test matches 5 run say PASS - all five fish reached water
execute unless score #wet floppy.test matches 5 run say FAIL - fewer than five fish reached water
scoreboard objectives remove floppy.test
