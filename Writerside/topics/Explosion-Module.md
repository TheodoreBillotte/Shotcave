# Explosion Action

Registry key: `explosion` &middot; Class: `ExplosionModule`

## Description
Creates a custom Shotcave explosion at the event location. Unlike a vanilla explosion, it deals a fixed
amount of damage in a radius and can apply [chemistry effects](Chemistry.md) to victims.

## Parameters
`range` (Double, default `5.0`)
: The explosion radius, in blocks.

`damage` (Double, default `15.0`)
: The damage dealt at the centre.

`player-friendly` (Boolean, default `true`)
: When `true`, players are not harmed.

`source` (Entity UUID, default *event entity*)
: The entity credited as the source of the damage. Defaults to the event's entity.

`effects` (Section, default *none*)
: [Effects](Chemistry.md) applied to victims, written as `<effect>: <duration>`.

## Example
```yaml
on-death:
  explosion:
    source: "{killer_uuid}"
    player-friendly: false
    damage: 10
    range: 5
```
