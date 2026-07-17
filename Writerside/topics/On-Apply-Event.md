# On Apply Event

Registry key: `on-apply` &middot; Class: `OnEffectApplyModule`

## Description
Triggered when a [chemistry effect](Chemistry.md) is applied to an entity. Runs its nested modules in
the effect's context. Used inside `chemistry/effects.yml`.

## Variables
The effect's variables are available, including `effect_interval` and `effect_duration`, and the
affected entity's context.

## Example
```yaml
# chemistry/effects.yml
burn:
  elements: [fire]
  interval: 20
  modules:
    on-apply:
      burn: 25
```
