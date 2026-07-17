# Damage Action

Registry key: `damage` &middot; Class: `DamageEntityModule`

## Description
Damages the event's living entity with the reason `UNKNOWN`. For an entity event this is the event
entity; for a bullet event it is the bullet's shooter (if living).

## Parameters
`damage` (Double, default `1`)
: The amount of damage to deal.

## Example
```yaml
on-update:
  cooldown: 20
  modules:
    damage: 1
```
