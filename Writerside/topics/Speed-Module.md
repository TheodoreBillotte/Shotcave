# Speed Action

Registry key: `speed` &middot; Class: `SpeedEntityModule`

## Description
Sets the movement speed of the current living entity.

## Parameters
`speed` (Double, default `1`)
: The new speed value.

## Example
```yaml
on-damaged:
  speed: 1.6
```

> This is only implemented for living entities. The bullet, armor and weapon branches are currently
> disabled in code, so `speed` has no effect on those objects.
> {style="warning"}
