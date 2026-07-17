# Following Block Display Action

Registry key: `following-block-display` &middot; Class: `FollowingBlockDisplayEntityModule`

## Description
Creates a `BlockDisplay` that follows the current entity, automatically sized to that entity's width
and height. Useful for wrapping a mob in a decorative block shell.

## Parameters
`material` (Material, default `STONE`)
: The block used for the following display.

`offset` (Vector, default `0,0,0`)
: The offset from the followed entity.

## Example
```yaml
on-spawn:
  following-block-display:
    material: SLIME_BLOCK
```
