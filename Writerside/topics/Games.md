# Games

The `games.yml` file defines **game structures**. A game structure is a complete, reusable template
for a run: which world the dungeon is generated in, how big it is, which [levels](Levels.md) it contains,
the starting equipment, and the player limits.

This file is located in the `plugins/Shotcave` directory and is generated automatically on first startup.

> When a player runs `/sc game create [structure]`, Shotcave looks up the structure by its **key** in this file.
> If no name is given, the `default-game-structure` from [`config.yml`](Configurations.md) is used.
> {style="note"}

## General structure

Each game structure is defined under a unique key. The bundled file ships with `normal`, `1player`,
`debug` and `debug_hell`.

```yaml
normal:
  world: flat
  dungeon-height: 120
  dungeon-size: 400

  min-players: 1
  max-players: 4

  lobby:
    spawn-offset:
      x: 35.5
      y: 1.5
      z: 24.5
      yaw: 90
    rooms: lobby

  levels:
    - coalmine_1
    - coalmine_2
    - coalmine_3
    - hell_3
  max-weapons: 3
  regeneration: false
  glowing: true
  gamemode: ADVENTURE
  equipment:
    inventory:
      0:
        type: WEAPON
        weapon-type: Knife
      1:
        type: WEAPON
        weapon-type: Darter
```

## Attributes

`world` (String)
: The name of the **physical Bukkit world** the dungeon is generated in. This world must already be
loaded on the server. Shotcave never creates it.

`dungeon-height` (Integer)
: The Y level at which the dungeon is built.

`dungeon-size` (Integer)
: The horizontal size, in blocks, reserved for the dungeon. Concurrent games are spaced apart on the
X axis by `dungeon-size + 100`, so this also controls how far apart simultaneous games sit.

`min-players` (Integer)
: The minimum number of players required before the host can start the game.

`max-players` (Integer)
: The maximum number of players allowed to join.

`lobby.spawn-offset` (Section)
: The `x`, `y`, `z` (and optional `yaw`) offset, relative to the generated lobby, where players spawn
while waiting.

`lobby.rooms` (String)
: The room group used to build the waiting lobby. See [Levels](Levels.md) for how room groups work.

`levels` (List of String)
: The ordered list of [level](Levels.md) IDs (keys in `levels.yml`) that make up the run. Players
progress through them in order; the game is won after the last one.

`max-weapons` (Integer)
: The maximum number of weapons a player can carry at once.

`regeneration` (Boolean)
: Maps to the world's `naturalRegeneration` behavior. The bundled structures set this to `false`.

`glowing` (Boolean)
: Whether players glow (are outlined) for their teammates.

`gamemode` (Enum, optional)
: The Bukkit `GameMode` assigned to players inside the game. Defaults to `ADVENTURE`; the `debug`
structure uses `CREATIVE`.

`equipment.inventory` (Section)
: The starting inventory, keyed by hotbar **slot number**. Each entry is a
[loot entry](Loot-Tables.md#entry-types) — usually a `WEAPON` (with `weapon-type`), but any loot
entry type works.

> When a game is created, Shotcave sets a number of world **gamerules** on the whole `world`
> (for example `doDaylightCycle`, `doMobSpawning`, `doFireTick`, `randomTickSpeed`) and does not
> restore them afterwards. Always use a **dedicated world** for Shotcave dungeons.
> {style="warning"}

## Fields parsed but not applied

The following keys exist in the bundled file but are **not currently read** by the plugin. They are
reserved for future use and have no effect:

`friendly-fire` (Boolean)
: Parsed, but ally-on-ally damage is always disallowed regardless of this value.

`difficulty.health-multiplier`, `difficulty.damage-multiplier`, `difficulty.speed-multiplier` (Number)
: Present in every bundled structure but never consumed by the game logic.

> See also: [Levels](Levels.md) for what each entry of `levels:` contains, and
> [Weapons](Weapons.md) / [Armors](Armors.md) for valid `equipment` entries.
> {style="note"}
