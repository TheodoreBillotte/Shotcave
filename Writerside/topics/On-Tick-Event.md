# On Tick Event

Registry key: `on-tick` &middot; Class: `OnEffectTickModule`

## Description
Triggered every `interval` ticks while a [chemistry effect](Chemistry.md) is active on an entity. Runs
its nested modules in the effect's context. Used inside `chemistry/effects.yml`.

The `interval` is set on the effect itself, not on this module.

## Variables
The effect's variables (`effect_interval`, `effect_duration`) and the affected entity's context are
available.

## Example
```yaml
# chemistry/effects.yml
frost:
  elements: [ice]
  interval: 10
  modules:
    on-tick:
      damage: 1
      add-potion-effect:
        SLOWNESS:
          duration: 12
          amplifier: 2
```
