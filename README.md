# Floppy

Floppy aims each stranded fish's jump toward nearby water. It searches up to five blocks along X and Z and two blocks vertically. Each flop covers about a block on flat ground, with shorter hops near the bank. Minecraft controls the jump height and timing. If no water is in range, the fish flops normally. Fish aim straight at the water and can still get stuck behind obstacles.

## Install

Remove older Floppy jars before installing `floppy-1.2.0-fix.jar`. Restart the game or server after replacing the jar.

- **Singleplayer or Open to LAN** — Put the jar in the host's Fabric, NeoForge or Forge instance under `mods/`. Guests do not need it.
- **Dedicated server** — Install one copy in the server folder listed below. Players can join without Floppy. A client installation alone cannot change fish on a remote server.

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

The build compiles against 1.21.1. On Fabric 1.21.x, Loom remaps the fish mixin and an accessor for the world field, which stays stable across the 1.21.9 method rename. Forge, NeoForge and Fabric 26.x use Mojang names. The mixin handles the 1.21.11 package move.

In `AbstractFish.aiStep`, Floppy replaces the random horizontal velocity just before `setOnGround(false)`. This happens once per flop, before Minecraft moves the fish. Fabric loads the mixin in both launch environments so it can run on the integrated server. Only the logical server changes velocity. Spigot and Paper steer grounded fish during Bukkit's air-loss event, before vanilla adds its random movement.

### Test in Minecraft Java 1.21.1

Copy the entire [floppy_test folder](tests/floppy_test) into a **disposable** world's `datapacks/` folder. The test replaces blocks from `0 197 0` through `24 204 24` in the Overworld. With commands enabled, run the following in that world. Wait for the terrain to load after teleporting.

```text
/reload
/gamemode spectator
/tp 12 210 12
/function floppy_test:start
```

The test spawns two cod, a salmon, a pufferfish and a tropical fish on dry stone around a recessed pool. One cod starts diagonally from the corner. Look for two `PASS` messages in chat. The first checks that all five fish left the ground and moved closer on their first jump. The second checks that all five occupy water blocks after 80 ticks (four seconds).

On Spigot, the diagonal cod sometimes needs another hop. If only the second check fails, watch whether it reaches the pool over the next second. In tests on Spigot 1.21.1, the slowest arrival took 95 ticks.

## License

MIT. See [LICENSE.md](LICENSE.md).
