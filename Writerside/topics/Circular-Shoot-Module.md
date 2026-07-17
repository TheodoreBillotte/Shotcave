# Circular Shoot Action

Registry key: `circular-shoot` &middot; Class: `CircularShootModule`

## Description
Fires a [weapon](Weapons.md) evenly around a horizontal circle (a bullet-hell ring). A nearest ally must
be within range for the burst to fire, but the shots themselves go out in every direction.

## Parameters
`weapon` (Weapon ID)
: The gun to fire.

`range` (Double, default `10.0`)
: The aim/gate range. For a `laser` gun, the gun's own range is used instead.

`rays` (Integer, default `8`)
: The number of evenly spaced shots around the circle.

`offset` (Vector, default `0,0,0`)
: Muzzle offset from the event location.

## Example
```yaml
on-update:
  cooldown: 60
  modules:
    circular-shoot:
      weapon: Darter
      rays: 12
```

> Set `rays` to at least `1`; a value of `0` produces an invalid angular step.
> {style="warning"}
