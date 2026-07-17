# On Ground Action

Registry key: `on-ground` &middot; Class: `OnGroundEntityModule`

## Description
Teleports the current configurable entity down to the lowest solid block beneath it, plus an offset.
Useful for snapping displays or summons onto the floor.

## Parameters
`x` / `y` / `z` (Double, default `0`)
: The offset added to the ground location. These keys are read directly from the module section.

## Example
```yaml
on-spawn:
  on-ground:
    y: 0.5
```
