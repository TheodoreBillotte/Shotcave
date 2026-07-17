# Remove Action

Registry key: `remove` &middot; Class: `RemoveModule`

## Description
Removes the current modular object from the game. The effect depends on what the module is attached to:

- an **entity** is removed,
- a **bullet** is despawned,
- a **loot crate** is removed.

Other object types are ignored.

## Parameters
This action takes no parameters.

## Example
```yaml
on-damaged:
  if:
    condition: '"{event_cause}" == "EXPLOSION"'
    then:
      explosion:
        damage: 15
        range: 3
      remove: true
```
