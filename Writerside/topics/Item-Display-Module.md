# Item Display Action

Registry key: `item-display` &middot; Class: `ItemDisplayEntityModule`

## Description
Configures the current entity when it is an `ItemDisplay`: its item, transform, billboard and
visibility. On any other entity it does nothing.

## Parameters
`item` (Section, default `BARRIER`)
: The item to display, built with the standard item builder. If absent, a `BARRIER` is used.

`translation` (Vector, default `0,0,0`)
: The display translation.

`scale` (Vector, default `0,0,0`)
: The display scale.

`billboard` (Billboard, default *center*)
: The billboard constraint (how the display faces the camera).

`visible` (Boolean, default `true`)
: Whether the display is visible by default.

## Example
```yaml
on-spawn:
  item-display:
    item:
      material: DIAMOND_SWORD
    billboard: CENTER
    scale:
      x: 1
      y: 1
      z: 1
```
