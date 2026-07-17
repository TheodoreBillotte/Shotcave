# Particle Action

Registry key: `particle` &middot; Class: `ParticleModule`

## Description
Spawns particles at the event location plus an optional offset.

## Parameters
`type` (Particle, default `FLAME`)
: The particle type. If it cannot be resolved, nothing happens.

`count` (Integer, default `5`)
: Number of particles.

`location` (Vector, default `0,0,0`)
: Offset added to the event location before spawning.

`offset` (Vector, default `0,0,0`)
: Random spread applied to the particles (the Bukkit x/y/z offset).

`extra` (Integer, default `0`)
: Particle speed / extra data. Ignored when `color` is set.

`color` (Color, default *none*)
: A colour for colourable particles (`RRGGBB` or `r/g/b` channels). When set, `extra` is not used.

## Example
```yaml
on-update:
  cooldown: 5
  modules:
    particle:
      type: SNOWFLAKE
      count: 7
      offset:
        x: 0.2
        y: 0.5
        z: 0.2
      location:
        y: 1
```
