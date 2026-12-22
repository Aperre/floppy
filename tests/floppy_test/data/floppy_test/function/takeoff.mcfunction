# Fish start 6 or sqrt(72) blocks from the pool center. Require both lift and progress.
scoreboard players set #jumps floppy.test 0
execute as @e[tag=floppy_trial,tag=!floppy_diagonal] at @s if block ~ ~-0.1 ~ air positioned 12.5 200 12.5 if entity @s[distance=..5.9] run scoreboard players add #jumps floppy.test 1
execute as @e[tag=floppy_trial,tag=floppy_diagonal] at @s if block ~ ~-0.1 ~ air positioned 12.5 200 12.5 if entity @s[distance=..8.38] run scoreboard players add #jumps floppy.test 1
execute if score #jumps floppy.test matches 5 run say PASS - all five fish jumped toward water
execute unless score #jumps floppy.test matches 5 run say FAIL - at least one fish missed its first jump toward water
