# Block Display Action

Registry key: `block-display` &middot; Class: `BlockDisplayEntityModule`

## Description
Configures the current entity when it is a `BlockDisplay`: its block, transform (translation and scale)
and visibility. On any other entity it does nothing.

## Parameters
`material` (Material, default `STONE`)
: The block shown by the display.

`translation` (Vector, default `0,0,0`)
: The display translation.

`scale` (Vector, default `0,0,0`)
: The display scale. Provide a non-zero vector or the display will be invisible.

`visible` (Boolean, default `true`)
: Whether the display is visible by default.

## Example
```yaml
on-spawn:
  block-display:
    material: MAGMA_BLOCK
    scale:
      x: 1
      y: 1
      z: 1
```
