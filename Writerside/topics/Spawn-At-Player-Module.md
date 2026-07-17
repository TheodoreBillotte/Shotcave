# Player Spawn Action

Registry key: `player-spawn` &middot; Class: `SpawnAtPlayerModule`

## Description
Spawns a mob at the location of the nearest attackable **ally**. Despite the name, the search targets
allies (players and their summons), not strictly players. If no ally is found in range, nothing spawns.

## Parameters
`mob-id` (Entity ID, default *none*)
: The [entity](Entities.md) to spawn.

`amount` (Integer)
: How many to spawn.

`range` (Integer, default `15`)
: The search radius for the nearest ally.

`is-important` (Boolean, default `false`)
: Whether the spawned mobs count toward the level's kill goal.

## Example
```yaml
on-update:
  cooldown: 100
  modules:
    player-spawn:
      mob-id: BabySpider
      amount: 2
      range: 20
```
