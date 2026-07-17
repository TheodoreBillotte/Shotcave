# Loot Tables

The `loottables.yml` file defines **loot tables**: reusable, randomized lists of rewards. Loot tables
are used everywhere something can drop — enemy drops, [loot crates](Loot-Crates.md), shop displays,
treasure rooms and boss rewards.

Loot tables can nest into each other (an entry can roll another loot table), which lets you compose
small tables into large ones.

This file is located in the `plugins/Shotcave` directory.

## General structure

```yaml
random-collectible:
  random-type: WEIGHTED
  entries:
    1:
      type: AMMO
      weight: 200
      amount: 100
    2:
      type: HEALTH
      weight: 200
      amount: 2~4
    3:
      type: MONEY
      weight: 400
      amount: 1~3
    4:
      type: KEY
      weight: 15
```

Each table has a **key** (its ID), an optional randomization mode, an optional adaptive setting, and an
`entries` map. Entry keys are arbitrary and only used to keep entries distinct in YAML.

## Randomization modes

`random-type` (Enum, optional)
: Controls how entries are rolled. Defaults to `DROP` if omitted.

<deflist>
<def title="DROP">
Every entry is rolled <b>independently</b> against its own <code>probability</code> (a percentage).
Any number of entries — including none — can drop. Use this for enemy drops and crates where each
reward is a separate chance.
</def>
<def title="WEIGHTED">
<b>Exactly one</b> entry is chosen, picked by its <code>weight</code> relative to the other entries.
Use this to guarantee a single result, such as picking one random weapon.
</def>
</deflist>

> Use `probability` on entries for `DROP` tables and `weight` on entries for `WEIGHTED` tables.
> A common mistake is writing `name:` instead of `random-type:` — Shotcave warns about this.
> {style="warning"}

## Adaptive loot

`adaptive.reroll-chance` (Double, percent, optional)
: Gives the table a chance to roll additional rewards based on the number of players, so bigger teams
receive more loot. Defaults to `1`% (effectively off) when omitted.

```yaml
loot-boss:
  adaptive:
    reroll-chance: 50
  random-type: DROP
  entries:
    1:
      type: LOOT_TABLE
      loot-id: random-collectible
      probability: 100
```

## Entry types {id="entry-types"}

Every entry has a `type`. The other fields depend on that type.

| `type` | Extra fields | Result |
|--------|-------------|--------|
| `EMPTY` | — | Nothing. Useful as a "no drop" slot. |
| `ITEM` | `material` | A plain Minecraft item. |
| `WEAPON` | `weapon-type`, optional `weapon-id` | A [weapon](Weapons.md). |
| `ARMOR` | `armor-type` | An [armor](Armors.md) piece. |
| `AMMO` | `amount` | An ammo collectible. |
| `HEALTH` | `amount` | A health collectible. |
| `MONEY` | `amount` | Money (gems). |
| `KEY` | `amount` | A key collectible. |
| `LOOT_TABLE` | `loot-id`, optional `amount` | Rolls another loot table. `amount` rolls it repeatedly. |

### Common entry fields

`weight` (Integer)
: Relative weight for `WEIGHTED` tables.

`probability` (Integer, percent)
: Independent drop chance for `DROP` tables.

`amount` (Integer or Range)
: How many to give. Accepts a single number (`100`) or a `min~max` range (`2~4`, `10~20`) that is
rolled per drop.

## Nesting example

Tables reference other tables through `LOOT_TABLE` entries, which is how the bundled config builds a
crate out of smaller pools:

```yaml
barrel:
  random-type: DROP
  adaptive:
    reroll-chance: 50
  entries:
    1:
      type: LOOT_TABLE
      loot-id: random-barrel-collectible
      probability: 100
    2:
      type: LOOT_TABLE
      loot-id: random-weapon-tier-1
      probability: 20
    3:
      type: LOOT_TABLE
      loot-id: random-low-tier-armor
      probability: 20
```

> Loot tables are referenced by [entities](Entities.md) (`loot-id`), [loot crates](Loot-Crates.md)
> (`loot-id`), and the [`drop`](Drop-Module.md) action.
> {style="note"}
