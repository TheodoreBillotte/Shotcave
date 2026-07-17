# Loot Crates

The `lootcrates.yml` file defines **loot crates**: breakable blocks that drop a [loot table](Loot-Tables.md)
when destroyed. Crates are the barrels, pots, beehives and TNT blocks scattered through the dungeon.

A crate ties a **block** to a **loot table** and a **break sound**, and can carry
[modules](Weapon-Module.md) that react to crate events (for example spawning bees, or exploding).

This file is located in the `plugins/Shotcave` directory.

## General structure

```yaml
barrel:
  block: BARREL
  loot-id: barrel
  sound:
    break:
      name: ENTITY_ZOMBIE_BREAK_WOODEN_DOOR
      volume: 1
      pitch: 1
      random-offset: 0.2
```

## Attributes

`block` (Material)
: The block that represents the crate in the world and is broken to open it.

`build-block` (Material, optional)
: An alternate block used when the crate is placed as a **room template** marker, when it differs from
`block`. For example `snifferegg` displays a `SNIFFER_EGG` but is authored with a `BARREL` marker.

`loot-id` (String)
: The [loot table](Loot-Tables.md) rolled when the crate is opened. Optional when the crate's behavior
is driven entirely by modules (as with the `explosive` crate).

`sound.break` (Section)
: The sound played on break. Fields: `name` (a Bukkit sound), `volume`, `pitch`, and `random-offset`
(random pitch variance).

`modules` (Section, optional)
: [Modules](Weapon-Module.md) attached to crate events.

## Crate events

Crates react through these event wrappers:

<deflist>
<def title="on-open">
Fires when the crate is opened. Exposes <code>opener_*</code> variables plus writable
<code>event_cancel</code> and <code>event_should_loot</code>. Setting <code>event_cancel</code> to
<code>true</code> prevents the crate from opening.
</def>
<def title="on-damaged">
Fires when the crate takes damage. Exposes <code>event_damage</code>, <code>event_cause</code>,
<code>event_cancel</code> and the <code>opener_*</code>/<code>weapon_*</code> of the attacker.
</def>
</deflist>

### Example: spawning enemies on open

```yaml
beehive:
  block: BEE_NEST
  loot-id: beehive-loot
  sound:
    break:
      name: ENTITY_ZOMBIE_BREAK_WOODEN_DOOR
      volume: 1
      pitch: 1
      random-offset: 0.2
  modules:
    on-open:
      spawn:
        mob-id: BeeSmall
        amount: 3
```

### Example: an exploding crate

```yaml
explosive:
  block: TNT
  sound:
    break:
      name: ENTITY_TNT_PRIMED
      volume: 1
  modules:
    on-damaged:
      if:
        condition: '"{event_cause}" == "EXPLOSION" || "{event_cause}" == "LASER" || "{event_cause}" == "PROJECTILE"'
        then:
          explosion:
            player-friendly: false
            damage: 15
            range: 3
          remove: true
    on-open:
      var:
        name: 'event_cancel'
        value: true
```

## Collectibles

The `collectibles.yml` file defines how **pickups** (ammo, health, money, keys, generic items, armor)
appear in the world and how players collect them. The keys correspond to the loot entry types that
produce world pickups.

```yaml
money:
  collect-methods: [RIGHT_CLICK, INSTANT]
  material: EMERALD

ammo:
  collect-methods: [RIGHT_CLICK, SNEAK]
  material: IRON_INGOT
  merge-amount: false
```

`collect-methods` (List of Enum)
: How the pickup can be collected. Values: `RIGHT_CLICK`, `SNEAK`, `INSTANT` (auto-collected on
contact).

`material` (Material)
: The item used to display the collectible in the world.

`merge-amount` (Boolean, optional)
: Whether nearby collectibles of the same kind stack their amounts together.

> Collectible amounts come from the [loot table](Loot-Tables.md) entry that produced them
> (`AMMO`, `HEALTH`, `MONEY`, `KEY`).
> {style="note"}
