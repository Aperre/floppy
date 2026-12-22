# Keep a dry border around every spawn so other water cannot win the search.
tag @e[tag=floppy_trial] remove floppy_trial
fill 0 197 0 24 199 24 minecraft:stone
fill 0 200 0 24 204 24 minecraft:air
fill 11 198 11 13 199 13 minecraft:water
summon minecraft:cod 6.5 200 12.5 {Tags:["floppy_trial"],PersistenceRequired:1b}
summon minecraft:salmon 18.5 200 12.5 {Tags:["floppy_trial"],PersistenceRequired:1b}
summon minecraft:pufferfish 12.5 200 6.5 {Tags:["floppy_trial"],PersistenceRequired:1b}
summon minecraft:tropical_fish 12.5 200 18.5 {Tags:["floppy_trial"],PersistenceRequired:1b}
summon minecraft:cod 6.5 200 6.5 {Tags:["floppy_trial","floppy_diagonal"],PersistenceRequired:1b}
scoreboard objectives add floppy.test dummy
schedule function floppy_test:takeoff 4t
schedule function floppy_test:arrival 80t
