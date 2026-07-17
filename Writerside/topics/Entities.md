# Entities

The `entities.yml` file defines the **mobs** in the game: enemies, bosses, allies and neutral entities.
Each entry sets an entity's base stats (health, damage, speed…), a large set of behavior flags, its
loot, and an optional [module](Entity-Module.md) script that fully customizes its behavior.

This file is located in the `plugins/Shotcave` directory.

> Mobs are referenced by their key from [levels](Levels.md) (`mobs:` and `boss:`) and can be spawned
> for testing with [`/sc mob <id>`](Commands.md#mob).
> {style="note"}

## General structure

Each mob is defined under a unique key. Attributes are plain key/value pairs; behavior goes under
`modules:`.

```yaml
MinerZombie:
  hp: 10
  damage: 1
  knockback: 0.3
  speed: 1
  entity-type: ZOMBIE
  is-enemy: true
  loot-id: loot-miner-zombie
  is-headshottable: true
  modules:
    on-spawn:
      equipment:
        main:
          type: ITEM
          material: STONE_PICKAXE
        helmet:
          type: ARMOR
          armor-type: ZombieMinerHead
```

> The mob's **display name** is not set here. It comes from the `enemy.<key>` key in the
> [language files](Configurations.md) (for example `enemy.MinerZombie`). A `name:` field in
> `entities.yml` is ignored.
> {style="warning"}

## Core attributes

`entity-type` (String)
: The base entity. Accepts any Bukkit `EntityType` (`ZOMBIE`, `SKELETON`, …) or, when
[MythicMobs](API.md) is installed, a Mythic mob ID. Default `PIG`.

`is-enemy` (Boolean)
: Whether the mob is hostile and counts as an enemy. Default `true`.

`hp` (Integer)
: Maximum health. Default `-1`, which keeps the entity type's vanilla max health.

`damage` (Integer)
: Damage dealt per attack. Default `1`.

`speed` (Double)
: Movement speed multiplier. Default `1.0`.

`knockback` (Double)
: Knockback dealt on attack. Default `0.4`.

`range` (Double)
: Targeting/aggro range, in blocks. Default `30.0`.

`loot-id` (String, optional)
: The [loot table](Loot-Tables.md) dropped on death.

`elements` (List of String, optional)
: [Chemistry](Chemistry.md) elements the mob is made of (for example `[tnt]`), used for reactions.

## Physical modifiers

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `knockback-resistance` | Double | `0.0` | Resistance to being knocked back. |
| `scale` | Double | `1.0` | Body scale. |
| `step-height` | Double | `0.6` | How high the mob steps up automatically. |
| `jump-strength` | Double | `0.42` | Jump power. |
| `gravity` | Double | `0.08` | Gravity strength. |
| `burn-time` | Double | `0.0` | Seconds the mob burns on spawn. |

## Behavior flags

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `is-invulnerable` | Boolean | `false` | Immune to damage. |
| `can-damage` | Boolean | `true` | Whether the mob can deal damage. |
| `is-baby` | Boolean | `false` | Spawn as a baby variant. |
| `is-invisible` | Boolean | `false` | Invisible entity. |
| `is-silent` | Boolean | `false` | Suppress entity sounds. |
| `has-saddle` | Boolean | `false` | Show a saddle (rideable-type mobs). |
| `has-ai` | Boolean | `true` | Whether vanilla AI is enabled. |
| `can-drown` | Boolean | `true` | Whether the mob can drown. |
| `passenger` | String | *(none)* | Another mob ID that rides this one. |
| `kill-on-passenger-death` | Boolean | `false` | Die when the passenger dies. |

## Headshots

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `is-headshottable` | Boolean | `false` | Whether the mob can take headshots for bonus damage. |
| `requires-headshot` | Boolean | `false` | Whether only headshots damage the mob. |
| `head-size` | Double | `0.5` | The size of the headshot hitbox. |

## Health bar

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `show-hp` | Boolean | `true` | Show a health bar above the mob. |
| `show-hp-after-damage` | Boolean | `false` | Only show the health bar once damaged. |

## Manual icon

`icon` (Section, optional)
: A [loot entry](Loot-Tables.md#entry-types) used as the mob's icon in the in-game manual. If omitted,
a default icon is used.

## Modules

The `modules` section is where a mob becomes interesting. It is a small scripting language of
**events**, **branches** and **actions** that reacts to what happens in the game.

```yaml
TNTZombie:
  hp: 20
  damage: 4
  is-headshottable: true
  elements: [tnt]
  modules:
    - on-spawn:
        var:
          name: "exploded"
          value: "false"
    - on-death:
        if:
          condition: '!{exploded}'
          then:
            - var:
                name: "exploded"
                value: "true"
            - explosion:
                source: "{killer_uuid}"
                player-friendly: false
                damage: 10
                range: 5
```

> The `modules` block accepts both a **mapping** (each event once) and a **list** (repeat the same
> event, as above). See [Entity Modules](Entity-Module.md) for the full reference of events, branches
> and actions, and [Variables](Variables.md) for the values you can read and write.
> {style="note"}
