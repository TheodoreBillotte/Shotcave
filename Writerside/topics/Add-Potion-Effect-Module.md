# Add Potion Effect Action

Registry key: `add-potion-effect` &middot; Class: `AddPotionEffectEntityModule`

## Description
Adds one or more **vanilla** potion effects to the event's living entity.

## Parameters
The module section is a map of potion effect type to its settings:

`<POTION_EFFECT_TYPE>` (Section)
: A vanilla `PotionEffectType` name. Each entry accepts:
: - `duration` (Integer, ticks)
: - `amplifier` (Integer)

## Example
```yaml
on-tick:
  add-potion-effect:
    SLOWNESS:
      duration: 12
      amplifier: 2
```
