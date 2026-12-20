# Floppy

Floppy helps stranded fish flop back to water. It adds a small horizontal push toward the closest water block within five blocks on X and Z and two blocks on Y. Vanilla still controls the jump. Modded fish that extend `AbstractFish` get the same behavior.

## Install

Use **one copy** of `floppy-1.2.0.jar` on the server. Remove any older Floppy jar first. Players can join without installing Floppy.

| Server | Folder | Minimum requirement |
| --- | --- | --- |
| Fabric | `mods/` | Loader 0.14.20 on 1.21.x or 0.16.14 on 26.x. No Fabric API required. |
| NeoForge | `mods/` | 21.1.1 on 1.21.1, or the first build for the matching game release |
| Forge | `mods/` | 52.0.0 on 1.21.1, or the first build for the matching game release |
| Spigot or Paper | `plugins/` | Bukkit API 1.21, with no additional plugin dependencies |

Use Java 21 for Minecraft 1.21.x and Java 25 for 26.x. The Fabric descriptor declares the common minimum. On 26.x, the loader must also understand Java 25 classes.

## Minecraft Java releases

The same jar covers all 18 [stable releases](https://meta.fabricmc.net/v2/versions/game) from 1.21.1 through [26.4.1](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4-1), checked on December 20, 2026. The table lists the first published Forge and NeoForge builds for each game release, including betas. A dash means that platform skipped the release.

| Minecraft | [Forge](https://files.minecraftforge.net/net/minecraftforge/forge/) | [NeoForge](https://maven.neoforged.net/releases/net/neoforged/neoforge/) | [Spigot](https://hub.spigotmc.org/versions/) | [Paper](https://fill.papermc.io/v3/projects/paper) |
| --- | --- | --- | --- | --- |
| 1.21.1 | 52.0.0 | 21.1.1 | Yes | Yes |
| 1.21.2 | — | 21.2.0-beta | Yes | — |
| 1.21.3 | 53.0.0 | 21.3.0-beta | Yes | Yes |
| 1.21.4 | 54.0.0 | 21.4.0-beta | Yes | Yes |
| 1.21.5 | 55.0.0 | 21.5.0-beta | Yes | Yes |
| 1.21.6 | 56.0.0 | 21.6.0-beta | Yes | Yes |
| 1.21.7 | 57.0.0 | 21.7.0-beta | Yes | Yes |
| 1.21.8 | 58.0.0 | 21.8.0-beta | Yes | Yes |
| 1.21.9 | 59.0.0 | 21.9.0-beta | Yes | Yes |
| 1.21.10 | 60.0.0 | 21.10.0-beta | Yes | Yes |
| 1.21.11 | 61.0.0 | 21.11.0-beta | Yes | Yes |
| 26.1 | 62.0.0 | 26.1.0.1-beta | Yes | — |
| 26.1.1 | 63.0.0 | 26.1.1.0-beta | Yes | Yes |
| 26.1.2 | 64.0.0 | 26.1.2.0-beta | Yes | Yes |
| 26.2 | 65.0.0 | 26.2.0.0-beta | Yes | Yes |
| 26.3 | 66.0.0 | 26.3.0.0-beta | Yes | Yes |
| 26.4 | 67.0.0 | 26.4.0.0-beta | Yes | Yes |
| 26.4.1 | 68.0.0 | 26.4.1.0-beta | Yes | Yes |

## Build and test

Run `./gradlew clean build` with JDK 25 (`.\gradlew.bat clean build` on Windows). The distributable is in `build/libs/`. The tests check steering and inspect the packaged mixin targets, including Fabric's intermediary names.

For a development server, run `./gradlew runServer`. To use the VS Code server launcher, run `./gradlew configureLaunch` first.

The build compiles against 1.21.1. On Fabric 1.21.x, Loom remaps the fish mixin and an accessor for the world field, which stays stable across the 1.21.9 method rename. Forge, NeoForge and Fabric 26.x use Mojang names. The mixin follows the 1.21.11 package move and runs at the end of `AbstractFish.aiStep`. Spigot and Paper use Bukkit's air-loss event to identify stranded fish.

### Live server check

In a disposable test world, run these commands from the server console. Wait for the forced chunk to load and each step to finish before reading the entity data. On Spigot, keep a player near the fish so the server ticks them. For a playerless test server, setting `entity-activation-range.animals` to `0` in the test world's Spigot settings also works.

```text
tick freeze
forceload add 0 0
fill 0 149 0 15 149 15 stone
setblock 9 150 7 water
summon cod 7.5 150.5 7.5 {NoGravity:1b,Tags:["steer"]}
tick step 1
data get entity @e[tag=steer,limit=1] Motion
summon cod 7.5 150 10.5 {OnGround:1b,Tags:["flop"]}
tick step 3
data get entity @e[tag=flop,limit=1] Pos
tick unfreeze
forceload remove 0 0
```

The first cod should move east with X velocity `0.005` on a modded server or about `0.00455` after drag on Bukkit. The second cod should bounce above Y 150. This exercises the fish tick itself, including the water lookup and velocity update.

## License

MIT. See [LICENSE.md](LICENSE.md).
