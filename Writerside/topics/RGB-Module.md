# RGB Action

Registry key: `rgb` &middot; Class: `RGBBulletModule`

## Description
Recolours a **laser bullet's** particle trail using red/green/blue channels. It only affects a
`LaserBullet`; on any other object it does nothing.

## Parameters
`r` (Integer, default `255`)
: Red channel (0–255).

`g` (Integer, default `255`)
: Green channel (0–255).

`b` (Integer, default `255`)
: Blue channel (0–255).

## Example
```yaml
# bullets.yml
on-shoot:
  rgb:
    r: 0
    g: 149
    b: 233
```
