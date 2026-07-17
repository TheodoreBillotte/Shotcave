# Actions

**Actions** are the leaf modules that actually *do* something: deal damage, spawn a mob, play a sound,
drop loot, teleport, and so on. They are the building blocks called by [events](Entity-Module.md#events)
and [branches](Branches.md).

Each action has its own page with parameters, defaults and an example. Most action values accept
[variables](Variables.md), written as `{variable_name}`.

> Values are resolved against the **current context**. For most events the "current" entity/location is
> derived from the event, not necessarily the module's owner. See
> [Target selection](Variables.md#event-variables).
> {style="note"}

> If an action you need is missing, you can register your own through the [API](API.md#custom-modules).
> {style="note"}

## Scalar shorthand

Many actions accept a single scalar instead of a full section:

```yaml
damage: 5
broadcast: "Hello"
drop: loot-table-id
burn: 100
remove: true
```

## General

[var](Variable-Module.md)
: Create or update a [variable](Variables.md).

[broadcast](Broadcast-Module.md)
: Broadcast a message to all players.

[drop](Drop-Module.md)
: Drop a [loot table](Loot-Tables.md) at the event location.

[remove](Remove-Module.md)
: Remove the current entity, bullet or crate.

[sound](Sound-Module.md)
: Play a sound.

[particle](Particle-Module.md)
: Spawn particles.

[explosion](Explosion-Module.md)
: Create a custom explosion.

## Spawning &amp; shooting

[spawn](Spawn-Module.md)
: Spawn a mob at the event location.

[player-spawn](Spawn-At-Player-Module.md)
: Spawn a mob at the nearest ally.

[shoot](Shoot-Module.md)
: Fire a weapon at the nearest ally.

[circular-shoot](Circular-Shoot-Module.md)
: Fire a weapon in a ring.

[spherical-shoot](Spherical-Shoot-Module.md)
: Fire a weapon in a scatter burst.

## Entity

[damage](Damage-Module.md)
: Damage the event entity.

[heal](Heal-Module.md)
: Heal the target.

[kill](Kill-Module.md)
: Kill the event entity.

[burn](Burn-Module.md)
: Set the entity on fire.

[speed](Speed-Module.md)
: Set movement speed.

[size](Size-Module.md)
: Resize a Slime/Phantom.

[color](Colorable-Module.md)
: Set a Colorable entity's dye colour.

[on-ground](On-Ground-Module.md)
: Teleport to the ground.

[metamorphosis](Metamorphosis-Module.md)
: Replace the entity with another.

[adaptive](Adaptive-Module.md)
: Scale stats by player count.

[equipment](Equipment-Module.md)
: Equip armor and items.

[lifespan](Lifespan-Module.md)
: Give the entity a limited lifespan.

## Effects

[add-potion-effect](Add-Potion-Effect-Module.md)
: Add vanilla potion effects.

[remove-potion-effect](Remove-Potion-Effect-Module.md)
: Remove specific potion effects.

[clear-potion-effect](Clear-Potion-Effect-Module.md)
: Remove all potion effects.

[add-custom-effect](Add-Custom-Effect-Module.md)
: Apply [chemistry effects](Chemistry.md).

[remove-custom-effect](Remove-Custom-Effect-Module.md)
: Remove specific chemistry effects.

[clear-custom-effect](Clear-Custom-Effect-Module.md)
: Remove all chemistry effects.

## Displays

[block-display](Block-Display-Module.md)
: Configure a BlockDisplay.

[item-display](Item-Display-Module.md)
: Configure an ItemDisplay.

[following-block-display](Following-Block-Display-Module.md)
: Attach a block display that follows the entity.

## Bullet

[hsv](HSV-Module.md)
: Recolour a laser trail (hue/saturation/value).

[rgb](RGB-Module.md)
: Recolour a laser trail (red/green/blue).

[ricochet](Ricochet-Module.md)
: Bounce a hit to nearby entities.

## Loot crate

[open](Open-Module.md)
: Open the current loot crate.

## Behavioral

[bee](Bee-Module.md)
: Configure a hostile bee.

[explosive](Explosive-Module.md)
: Explode on death or chain reaction.

[fire-trail](Fire-Trail-Module.md)
: Leave a trail of fire.

[leap](Leap-Module.md)
: Leap toward the target and launch mobs.

[cloud](Cloud-Module.md)
: Spawn a lingering effect cloud.

## Not registered by default

These action classes exist in the code but have no built-in YAML key. They are only usable if
registered through the [API](API.md):

[gravity](Gravity-Module.md), [scale](Scale-Module.md), [bullet size](Size-Bullet-Module.md).

> Control-flow modules (`if`, `while`, `for`, `random`, `delay`, `branch`,
> [`external-call`](External-Call-Module.md), phases) live on the [Branches](Branches.md) page.
> {style="note"}
