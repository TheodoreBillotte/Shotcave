# Cloud Action

Registry key: `cloud` &middot; Class: `CloudEntityModule`

## Description
Turns a `BlockDisplay` entity into a lingering `AreaEffectCloud`. On the action it initialises a spawn
delay; on each update it counts down (showing `CRIT` particles) and then spawns the cloud, removing the
display once the cloud dies. Only affects `BlockDisplay` entities.

## Parameters
`effect` (Section, default *none*)
: The potion effect applied inside the cloud.

`spawn-delay` (Integer, default `20`)
: Ticks before the cloud appears.

`color` (Section, default *none*)
: The cloud colour.

`duration` (Integer, default `200`)
: The cloud's lifetime in ticks.

`radius` (Double, default `3`)
: The cloud radius.

`duration-on-use` (Integer, default `100`)
: Duration change when an entity uses the cloud.

`is-single-use` (Boolean, default `false`)
: Whether the cloud is consumed on first use.

`radius-on-use` (Double, default `0.5`)
: Radius change when the cloud is used.

`radius-per-tick` (Double, default `0`)
: Radius change per tick.

## Example
```yaml
modules:
  cloud:
    spawn-delay: 20
    duration: 200
    radius: 3
    effect:
      type: POISON
      duration: 100
      amplifier: 1
```

> Attach `cloud` directly under `modules`. Nesting it inside an event wrapper prevents its update
> handler from being registered.
> {style="note"}
