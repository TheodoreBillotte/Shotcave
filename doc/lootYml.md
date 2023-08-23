# Minecraft Roguelike Documentation: `loot.yml` File

Documentation generated using [ChatGPT](https://chat.openai.com/), then reworked by hand.

The `loot.yml` file stores loot tables for generating random items and rewards in a game. The structure consists of different loot tables, each containing entries with specific types and probabilities.

## Table of contents
- [Minecraft Roguelike Documentation: `loot.yml` File](#minecraft-roguelike-documentation---lootyml--file)
    * [Loot Table Structure](#loot-table-structure)
    * [Randomization Type](#randomization-type)
        + [Drop Type](#drop-type)
        + [Weighted Type](#weighted-type)
    * [Entries](#entries)
        + [Empty Entry](#empty-entry)
        + [Item Entry](#item-entry)
        + [Weapon Entry](#weapon-entry)
        + [Collectible Entry (Ammo / Health)](#collectible-entry--ammo---health-)
        + [Loot Table Entry](#loot-table-entry)
    * [Example](#example)

<small><i><a href='http://ecotrust-canada.github.io/markdown-toc/'>Table of contents generated with markdown-toc</a></i></small>

## Loot Table Structure

Each loot table has the following structure:

```yaml
loot-table-name:
  random-type: RANDOM_TYPE
  entries:
    entry_id:
      type: ITEM_TYPE
      probability/weight: VALUE
      properties...
    ...
```

- `loot-table-name`: A unique name for the loot table.
- `random-type`: The type of randomization method used for selecting entries. Either `DROP` or `WEIGHTED`. Defaults to `DROP`.
- `entries`: A collection of entries within the loot table.

## Randomization Type

### Drop Type
```yaml
loot-table-name:
  random-type: "DROP"
  entries:
    entry-id:
      type: LOOT_TYPE
      probability: VALUE
      properties...
    ...
```
The `DROP` random type is based on drop probabilities. Each entry has a chance to be selected individually. This means that multiple entries, or none, might be selected.
Every entry needs a `probability` properties that otherwise defaults to 0.0. They are doubles from 0.0 to 100.0.

### Weighted Type

```yaml
loot-table-name:
  random-type: "WEIGHTED"
  quantity: QUANTITY
  entries:
    entry-id:
      type: LOOT_TYPE
      weight: VALUE
      properties...
```

The `WEIGHTED` random type selects items from the loot table based on specified weights. Higher weights mean higher chances of selection for the entry. 
Every entry needs a `weight` property that otherwise defaults to 0. They are positive integer numbers. The probability of an entry being picked is `weight / sumOfAllWeights`.

- `quantity`: determines the total number of items to be chosen from the loot table. Defaults to 1.

## Entries

Each entry within a loot table has the following structure:

```yaml
entry_id:
  type: LOOT_TYPE
  probability/weight: VALUE
  properties...
```

- `entry_id`: A unique identifier for the entry within the loot table.
- `type`: The type of the entry, which can be: `EMPTY`, ``ITEM``, ``WEAPON``, ``AMMO``, ``HEALTH``, or ``LOOT_TABLE``.
- `probability/weight`:
    - `probability`: Use if ``random-type`` is `DROP`. The probability of this loot table being selected as a drop (range: 0.0 to 100.0). Defaults to 0.0.
    - `weight`: Use if `random-type` is `WEIGHTED`. The relative likelihood of an entry being randomly selected, with higher weights increasing its chances of being chosen from the loot table. Defaults to 0.
- `properties`: Specific properties related to the type of entry.

### Empty Entry
Describes an entry that doesn't drop anything.
```yaml
type: "EMPTY"
probability/weight: VALUE
``` 

### Item Entry
Describes an entry for a dropped item with no particular properties.

```yaml
type: "ITEM"
item-type: ITEM_NAME
probability/weight: VALUE
amount: [MIN_AMOUNT, MAX_AMOUNT]
```

- `probability/weight`: The value used to determine how likely the entry is to be selected. See above for details.
- `amount`: The range of the quantity of the item that can be obtained, selected using a uniform probability. Defaults to `[1, 1]`.

### Weapon Entry

Describes an entry for a weapon, such as a gun.

```yaml
type: "WEAPON"
weapon-type: WEAPON_NAME
probability/weight: VALUE
amount: [MIN_AMOUNT, MAX_AMOUNT]
```
- `weapon-type`: The type of the weapon to be included in the loot, such as `Pistol`, `Shotgun`, `Sniper`, or `Knife`.
- `probability/weight`: The value used to determine how likely the entry is to be selected. See above for details.
- `amount`: The range of the quantity of the item that can be obtained, selected using a uniform probability. Defaults to `[1, 1]`.


### Collectible Entry (Ammo / Health)
Describes an entry for a collectible, such as ammo or health.

```yaml
type: "AMMO"/"HEALTH"
probability/weight: VALUE
amount: [MIN_AMOUNT, MAX_AMOUNT]
```
- `probability/weight`: The value used to determine how likely the entry is to be selected. See above for details.
- `amount`: The range of the quantity of the item that can be obtained, selected using a uniform probability. Defaults to `[1, 1]`.

### Loot Table Entry

Describes an entry that refers to another loot table. Unlike other entries, this type of entry might result in more than one item being dropped.

```yaml
type: "LOOT_TABLE"
probability/weight: VALUE
loot-id: LOOT_TABLE_NAME
```

- `probability/weight`: The value used to determine how likely the entry is to be selected. See above for details.
- `loot-id`: The name of the referenced loot table.

Note that no `amount` property is defined.

## Example

Here's an example of a `loot.yml` file with different loot tables and entries:

```yaml
random-collectible:
  random-type: WEIGHTED
  quantity: 1 # Optional if 1
    entries:
      1:
        type: AMMO
        weight: 20
        amount: [10, 20]
      2:
        type: HEALTH
        weight: 20
        amount: [1, 2]
      3:
        type: WEAPON
        weapon-type: Pistol
        weight: 20
        amount: [1, 1]

pot:
  random-type: DROP
  entries:
    1:
      type: ITEM
      item-type: EMERALD
      probability: 20
      amount: [1, 3]
    2:
      type: LOOT_TABLE
      loot-id: random-collectible
      probability: 2

```
