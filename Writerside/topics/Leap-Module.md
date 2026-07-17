# Leap Action

Registry key: `leap` &middot; Class: `LeapEntityModule`

## Description
Makes a mob leap toward its current target when the target is far enough away, and optionally launch
extra spawned mobs during the leap (used by spider-type bosses). The leap is gated by a cooldown.

## Parameters
`cooldown` (Integer, default `100`)
: Ticks between allowed leaps.

`range` (Integer, default `5`)
: The minimum distance to the target required to leap.

`mob-id` (Entity ID, default *none*)
: A mob launched alongside the leap. If invalid, a warning is logged and only the leap happens.

`amount` (Range, default *none*)
: How many mobs to launch, as a number or `min~max` range.

`spawn-offset` (Vector, default `0,0,0`)
: The spawn offset for launched mobs.

`power.entity.height` (Double, default `2`)
: Vertical aim height for the leaping mob's velocity.

`power.entity.velocity` (Double, default `1.4`)
: Leap velocity for the mob itself.

`power.spawned.height` (Double, default `2`)
: Vertical aim height for launched mobs.

`power.spawned.velocity` (Double, default `1.4`)
: Launch velocity for spawned mobs.

## Example
```yaml
modules:
  leap:
    cooldown: 80
    range: 6
    mob-id: BabySpider
    amount: "1~3"
    spawn-offset:
      x: 0
      y: 1
      z: 0
```

> The shipped `spawn-offset` key is what the code reads; an older `mob-offset` key is not recognised.
> {style="warning"}

> Attach `leap` directly under `modules`. Nesting it inside `on-spawn` prevents its update handler from
> being registered.
> {style="note"}
