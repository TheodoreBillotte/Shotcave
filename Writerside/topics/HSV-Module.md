# HSV Action

Registry key: `hsv` &middot; Class: `HSVBulletModule`

## Description
Recolours a **laser bullet's** particle trail using hue, saturation and value. It only affects a
`LaserBullet`; on any other object it does nothing.

## Parameters
`hue` (Double, default `0`)
: The hue component.

`saturation` (Double, default `1`)
: The saturation component.

`value` (Double, default `1`)
: The value (brightness) component.

## Example
```yaml
# bullets.yml — a bullet that cycles colour as it travels
on-travel:
  distance: 1
  modules:
    var:
      name: "shoot-hue"
      value: "{shoot-hue} + {change-rate}"
    hsv:
      hue: "{shoot-hue}"
      saturation: 1
      value: 1
```
