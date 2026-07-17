# Ricochet Action

Registry key: `ricochet` &middot; Class: `RicochetModule`

## Description
Bounces a hit from a victim to nearby entities, like a chain-lightning effect. It requires an event
that provides both a **damager** and a **weapon** (typically a bullet's `on-hit-entity`), and the
resolved victim must be a living entity.

## Parameters
`ricochets` (Integer, default `1`)
: Number of times the hit bounces.

`range` (Integer, default `0`)
: Search radius for the next bounce target.

`damage` (Double, default `0`)
: Damage dealt per bounce.

`particle-spacing` (Double, default `0.1`)
: Spacing of the trail particles between bounces.

`exclude-source` (Boolean, default `false`)
: When `true`, the original source is skipped as a bounce target.

`victim` (Entity UUID, default *event damager*)
: The starting victim. Defaults to the damager if unset.

## Example
```yaml
# bullets.yml
on-hit-entity:
  ricochet:
    victim: "{victim_uuid}"
    ricochets: 6
    range: 3
    damage: 5
```
