# Levels

The `levels.yml` file defines every **level** (also called a floor of the dungeon) that a
[game structure](Games.md) can use. A level describes how its maze is generated, which walls it is
built from, which enemies spawn, and which boss guards the exit.

This file is located in the `plugins/Shotcave` directory.

> A [game](Games.md) references levels by their key through its `levels:` list. The same level
> definition can be reused by several game structures.
> {style="note"}

## General structure

```yaml
coalmine_1:
  world: coalmine
  world-level-name: "1-1"

  generation:
    generator-type: SNAKE
    dungeon-rooms: 60
    room-size: 4
    room-height: 8
    branch-spawn-chance: 10
    branch-length: 8
    main-rotation-chance: 10
    branch-rotation-chance: 5
    treasure-spawn-chance: 20
    main-width: 2
    branch-width: 1
    boss-room-size: 5

  boss:
    - CorruptedMiner
  mob-spawn-chance: 2
  end-kill-percentage: 85
  mob-spawn-protection: 3

  wall-pattern: PERLIN_NOISE
  wall-blocks:
    - PACKED_MUD
    - COARSE_DIRT
    - BROWN_TERRACOTTA

  mobs:
    MinerZombie: 40
    MinerSkeleton: 10
    BabySpider: 35
  rooms:
    - coalmine
    - coalmine_boss_1
```

## Top-level attributes

`world` (String)
: A **display key**, not a physical world. It is used to look up the translated level name
(`world.<world>` in the language files). Every level of a run is built in the game structure's real
`world`.

`world-level-name` (String)
: The short label shown to players, for example `"1-1"`.

`boss` (String or List of String)
: The boss [entity](Entities.md) spawned in the boss room. May be a single ID or a list.

`mob-spawn-chance` (Integer)
: The per-eligible-room chance (roughly, one in N) that regular enemies spawn. Lower is more frequent.

`end-kill-percentage` (Integer, optional)
: The percentage of *important* enemies that must be killed before the boss room opens.

`mob-spawn-protection` (Integer)
: The number of rooms around the entrance where enemies never spawn.

`branch-important` (Boolean, optional)
: When `true`, enemies in branches count as important toward `end-kill-percentage`.

`wall-pattern` (Enum)
: The algorithm used to distribute `wall-blocks`. The bundled levels use `PERLIN_NOISE`.

`wall-blocks` (List of Material)
: The blocks the level walls are built from. Repeating a material makes it more common (it acts as a
weight), as in `coalmine_3` which lists `COARSE_DIRT` and `BROWN_TERRACOTTA` several times.

`mobs` (Section)
: A map of [entity](Entities.md) ID to **spawn weight**. Higher weights spawn more often relative to
the others in the same level.

`rooms` (List of String)
: The room groups used during generation. Each group is a `rooms/<group>.yml` file exported with
[`/sc room`](Commands.md#room). Boss room groups are listed alongside normal ones.

## The `generation` section

These parameters drive the maze generator.

| Key | Type | Description |
|-----|------|-------------|
| `generator-type` | String | The generation algorithm. Built-in: `SNAKE`. Custom generators can be added through the [API](API.md). |
| `dungeon-rooms` | Integer | The target number of rooms placed in the main dungeon. |
| `room-size` | Integer | The width/length of a room, in blocks. |
| `room-height` | Integer | The interior height of a room, in blocks. |
| `main-width` | Integer | The width, in rooms, of the main path. |
| `branch-width` | Integer | The width, in rooms, of side branches. |
| `branch-spawn-chance` | Integer | The percent chance to spawn a branch at an eligible point. |
| `branch-length` | Integer | The maximum length of a branch, in rooms. |
| `branch-depth` | Integer | (Optional) How many times a branch may itself branch. |
| `branch-collision` | Boolean | (Optional) Whether branches may collide/merge with existing corridors. |
| `main-rotation-chance` | Integer | The percent chance the main path turns at each step. |
| `branch-rotation-chance` | Integer | The percent chance a branch turns at each step. |
| `treasure-spawn-chance` | Integer | (Optional) The percent chance a branch ends in a treasure room. |
| `boss-room-size` | Integer | The size, in rooms, of the boss arena. |

## Multi-floor levels

A level can be split into **floors** with their own spawn tables. Instead of a single top-level
`mobs`/`mob-spawn-chance`, define a `floors` section keyed by floor number:

```yaml
hell_1:
  # ... generation, boss, walls ...
  mob-spawn-protection: 2
  floors:
    1:
      mob-spawn-chance: 15
      mobs:
        MagmaCube: 40
        BurningSkeletonWeak: 4
    2:
      mob-spawn-chance: 6
      mobs:
        Hoglin: 20
        HoglinJockey: 10
        BatEnemy: 10
```

Each floor entry accepts its own `mob-spawn-chance` and `mobs` map, letting later floors host tougher
enemies with different frequencies.

> See also: [Entities](Entities.md) for the mob IDs referenced in `mobs` and `boss`, and
> [Games](Games.md) for how levels are assembled into a run.
> {style="note"}
