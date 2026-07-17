# Heal Action

Registry key: `heal` &middot; Class: `HealEntityModule`

## Description
Heals a target. For an **entity event**, it only heals when the entity is a player; for a **bullet
event**, it heals a living shooter. It does not generally heal arbitrary mobs.

## Parameters
`heal` (Double, default `1`)
: The amount of health to restore.

## Example
```yaml
on-kill:
  heal: 2
```
