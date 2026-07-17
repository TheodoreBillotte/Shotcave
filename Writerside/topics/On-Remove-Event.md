# On Remove Event

Registry key: `on-remove` &middot; Class: `OnEffectRemoveModule`

## Description
Triggered when a [chemistry effect](Chemistry.md) is removed from an entity (it expired or was cleared).
Runs its nested modules in the effect's context. Used inside `chemistry/effects.yml`.

## Variables
The effect's variables and the affected entity's context are available.

## Example
```yaml
# chemistry/effects.yml
on-remove:
  particle:
    type: SMOKE
    count: 5
```
