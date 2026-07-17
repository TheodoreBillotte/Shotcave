# Explosive Action

Registry key: `explosive` &middot; Class: `ExplosiveEntityModule`

## Description
Makes a mob explode when it dies, and optionally chain-explode when hit by another explosion. This is a
stateful module: it initialises on spawn, detonates on death, and can be triggered early by proximity or
by explosion damage.

- **On spawn** it records that the mob has not yet exploded.
- **On death** it detonates (player-friendly) once.
- **On damaged**, if `chain-reaction` is on and the damage reason is `EXPLOSION`, it kills the mob
  (triggering its own death explosion).
- **On update**, if `activate-radius` is non-zero and an ally is within `range`, it detonates.

## Parameters
`range` (Double, default `5.0`)
: The explosion radius.

`damage` (Double, default `15.0`)
: The explosion damage.

`chain-reaction` (Boolean, default `false`)
: Whether taking explosion damage makes this mob explode too.

`activate-radius` (Double, default `0.0`)
: When non-zero, the mob detonates if an ally comes within `range`. `0` disables proximity detonation.

`effects` (Section, default *none*)
: [Effects](Chemistry.md) applied to victims.

## Example
```yaml
modules:
  explosive:
    range: 5
    damage: 10
    chain-reaction: true
```

> Attach `explosive` directly under `modules`; it handles spawn, damage, death, and update dispatch
> itself.
> {style="note"}
