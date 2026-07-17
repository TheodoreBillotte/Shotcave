# Armors

The `armors.yml` file defines wearable **armor pieces**. Each piece provides vanilla defense plus a
set of Shotcave-specific bonus stats (bullet damage, cooldown reduction, luck, revive speed and more),
and can belong to an **armor set** that grants extra effects as more pieces are worn.

Armor sets are defined separately in `armor-sets.yml`.

Both files are located in the `plugins/Shotcave` directory.

> Armor pieces are handed out through [loot tables](Loot-Tables.md) with `type: ARMOR`,
> `armor-type: <key>`. Enemies also wear them via the [`equipment`](Equipment-Module.md) action.
> {style="note"}

## General structure

The equipment **slot** (helmet, chestplate, leggings, boots) is derived automatically from
`item.material`. A `PLAYER_HEAD` counts as a helmet, which is how custom-textured enemy heads work.

```yaml
GunnerChestplate:
  defense: 3
  bullet-damage: 15
  armor-set: Gunner
  item:
    material: LEATHER_CHESTPLATE
    name: "§eGunner Chestplate"
    color:
      r: 60
      g: 60
      b: 60
```

## Attributes

`item.material` (Material)
: **Required.** Determines both the appearance and the equipment slot. Non-wearable materials log a
warning.

`item.name` / `item.color` / `item.head-url` (varies)
: Standard item appearance fields (see [Weapons](Weapons.md#the-item-section)).

`armor-set` (String, optional)
: The [armor set](#armor-sets) this piece belongs to.

`defense` (Double)
: Vanilla armor points. Default `1`.

`defense-toughness` (Double)
: Vanilla armor toughness. Default `0`.

`speed` (Double)
: Flat movement-speed bonus. Default `0`.

`max-health` (Double)
: Bonus maximum health. Default `0`.

`bullet-damage` (Double, percent)
: Percentage bonus to ranged damage. `15` means +15%. Default `0`.

`melee-damage` (Double, percent)
: Percentage bonus to melee damage. Default `0`.

`cooldown-reduction` (Double)
: Weapon cooldown reduction. Default `0`.

`attack-speed` (Double)
: Attack-speed bonus. Default `0`.

`summon-life-duration` (Double)
: Extra lifespan for summoned allies. Default `0`.

`revive-reduction` (Double)
: Reduces the time needed to revive a fallen teammate. Default `0`.

`faint-time-bonus` (Integer, ticks)
: Extra time before a fainted wearer dies. Stored internally as milliseconds. Default `0`.

`effect-duration-bonus` (Double, percent)
: Percentage bonus to the duration of [effects](Chemistry.md) the wearer applies. Default `0`.

`luck` (Integer)
: Contributes to `armor_luck` and, in a set, to `armor_set_sum_luck`. Often used as a probability for
set effects. Default `0`.

`lore` (List of String, optional)
: Extra lore lines.

`properties` (Section, optional)
: Free-form values exposed as [variables](Variables.md) to this armor's [modules](Armor-Module.md).

## Armor sets

An armor set (`armor-sets.yml`) rewards wearing multiple matching pieces. It is organised into up to
**four steps**, keyed `1`–`4`, corresponding to how many pieces of the set the player is wearing. Each
step can define the same stat fields as an armor piece, plus its own [modules](Armor-Module.md).

The set as a whole can also define top-level `modules` and `properties`.

```yaml
IceRevenge:
  4:
    luck: 100
  modules:
    on-damaged:
      random:
        probability: "{armor_set_sum_luck}"
        modules:
          external-call:
            id: '{damager_uuid}'
            modules:
              add-custom-effect:
                frost: 200
```

In this example, once all four `IceRevenge` pieces are worn (`4`), the wearer has a chance — scaled by
the summed `luck` of the set — to freeze whoever hits them.

### Property priority

When a stat or property is defined in more than one place, the value is resolved in this order (highest
priority first):

1. The individual **armor piece**
2. The active **set step** (1–4)
3. The **set default** (top level)

### Set variables

Set modules can read the merged stats through `armor_set_*` variables (for example
`armor_set_sum_luck`, the sum of every worn piece's `luck`). See [Variables](Variables.md) for the full
list.

> Wearing a set is detected automatically as pieces are equipped and removed. See
> [Armor Modules](Armor-Module.md) for how the module hooks fire.
> {style="note"}
