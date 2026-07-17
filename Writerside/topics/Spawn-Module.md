# Spawn Action

Registry key: `spawn` &middot; Class: `SpawnModule`

## Description
Spawns a mob at the event location. The summoner and boss status are inherited from the event.

## Parameters
`mob-id` (Entity ID)
: The [entity](Entities.md) to spawn. If unknown, nothing happens.

`amount` (Integer, default `1`)
: How many to spawn.

`is-important` (Boolean, default `false`)
: Whether the spawned mobs count toward the level's kill goal.

## Example
```yaml
# lootcrates.yml
on-open:
  spawn:
    mob-id: BeeSmall
    amount: 3
```
