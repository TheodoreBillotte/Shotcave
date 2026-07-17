# Remove Potion Effect Action

Registry key: `remove-potion-effect` &middot; Class: `RemovePotionEffectEntityModule`

## Description
Removes the listed **vanilla** potion effect types from the event's living entity.

## Parameters
The module section is a map whose values are `PotionEffectType` names (the keys are arbitrary labels):

```yaml
remove-potion-effect:
  1: SLOWNESS
  2: POISON
```

## Example
```yaml
on-damaged:
  remove-potion-effect:
    a: SLOWNESS
```

> To remove **all** potion effects at once, use [`clear-potion-effect`](Clear-Potion-Effect-Module.md).
> {style="note"}
