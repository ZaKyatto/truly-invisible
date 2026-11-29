# Truly Invisible

A Fabric mod for Minecraft 26.3 that makes invisibility actually hide players.

In vanilla, an invisible player still gives themselves away: effect particles swirl around them,
death and advancement messages print their name, and mobs can still find them. Truly Invisible fixes
all of that, and every change can be configured or turned back to vanilla behavior.

## Features

### Hidden effect particles
Other players no longer see effect particles around an invisible player. By default this covers
every effect (speed, strength, ...), not just invisibility itself. The effects keep working as usual;
the mod only filters what other players are sent. Particles come back for everyone the moment
invisibility ends (expiry, milk, death, `/effect clear`). Invisible mobs can be included as well.

### Anonymous death, kill and advancement messages
When the player involved is invisible at the moment of the event, messages can be:

- **Obfuscated**: the player's name becomes scrambled text of a fixed length. Their team prefix,
  suffix and color are removed too, and so is the item name if they were the killer (including
  renamed items). Hovering or clicking the scrambled parts reveals nothing. The rest of the message
  stays readable, e.g. `Steve was slain by ████████ using [████████]`.
- **Hidden**: the message isn't broadcast at all.

This works for every vanilla death message, including "while trying to escape", "using [item]"
and fights where a mob was involved. If both the victim and the killer are invisible, both are hidden.
A victim's own death screen always shows their own name. Pet death messages sent to the owner are
covered too. The original message can be written to the server log so operators can still moderate.

### Invisible to mobs
Mobs can't detect or target an invisible player at all, regardless of distance, until the player
attacks them. Hostile and neutral mobs won't attack, and no mob will stare at or react to the player:

- A mob the player damages (melee, projectile, thrown potion, ...) fights back normally.
- Vanilla group retaliation still works: hitting a zombified piglin, wolf, bee, piglin, hoglin,
  iron golem and so on alerts the same mobs that vanilla would alert.
- Once the player stops attacking for a configurable time, those mobs forget about them again.
- Mobs that were already chasing the player give up when invisibility starts.
- When invisibility ends, everything returns to vanilla instantly.

Bosses (warden, ender dragon, wither) use vanilla detection by default.

## Installation

Requires **Fabric Loader** and **Fabric API**.

- **Server:** put the mod and Fabric API in the server's `mods` folder. Players can join with a
  plain vanilla client; nothing needs to be installed on their side.
- **Singleplayer / LAN:** put the mod and Fabric API in your client's `mods` folder.

## Configuration

The config file is created at `config/truly-invisible.properties` on first start. Every option is
explained in comments inside the file. Apply changes with `/trulyinvisible reload` (operators only)
or by restarting. Invalid values are reported in the log and replaced by their defaults.

| Option | Default | Description |
|---|---|---|
| `hideParticles` | `true` | Hide effect particles of invisible players from other players. |
| `hideAllEffectParticlesWhileInvisible` | `true` | `true`: hide the particles of every effect while invisible. `false`: only hide invisibility's own particles. |
| `selfSeesParticles` | `false` | Whether invisible players still see their own particles. |
| `applyToMobs` | `true` | Also hide the particles of invisible non-player entities. |
| `messageMode` | `OBFUSCATE` | `VANILLA`, `OBFUSCATE` or `HIDE` for death, kill and advancement messages involving an invisible player. |
| `logHiddenMessages` | `true` | Log the original text of every obfuscated or hidden message. |
| `mobDetectionMode` | `HIDDEN` | `VANILLA` (reduced range, armor increases visibility) or `HIDDEN` (undetectable until the player attacks). |
| `retaliationForgetSeconds` | `10` | Seconds after the last attack until retaliating mobs forget the player (1-3600). |
| `armorRevealsInHiddenMode` | `false` | If `true`, wearing any armor brings back vanilla detection. |
| `excludedMobs` | `minecraft:warden, minecraft:ender_dragon, minecraft:wither` | Entity IDs that always use vanilla detection. |
| `disabledDimensions` | *(empty)* | Dimension IDs in which every feature behaves like vanilla, e.g. `minecraft:the_nether`. |

To get fully vanilla behavior, set `hideParticles = false`, `messageMode = VANILLA` and
`mobDetectionMode = VANILLA`.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/trulyinvisible reload` | Operator (level 2) | Reloads the config file. Takes effect immediately. |

## Development

- Run a dev server: `./gradlew runServer`
- Run a dev client (singleplayer): `./gradlew runClient`
- Build the jar: `./gradlew build` (output in `build/libs`)

## License

[MIT](LICENSE)
