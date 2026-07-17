# Remove Custom Effect Action

Registry key: `remove-custom-effect` &middot; Class: `RemoveCustomEffectEntityModule`

## Description
Removes the listed Shotcave [chemistry effects](Chemistry.md) from the event's living entity.

## Parameters
The module value is a list of effect IDs:

```yaml
remove-custom-effect:
  - petroleum-soak
  - burn
```

## Example
```yaml
# chemistry/reactions.yml
on-trigger:
  explosion:
    range: 5
    damage: 20
  remove-custom-effect:
    - petroleum-soak
    - burn
```

> To remove **all** custom effects at once, use [`clear-custom-effect`](Clear-Custom-Effect-Module.md).
> {style="note"}
