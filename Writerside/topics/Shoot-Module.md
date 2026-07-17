# Shoot Action

Registry key: `shoot` &middot; Class: `ShootModule`

## Description
Makes the entity fire a [weapon](Weapons.md) toward the nearest attackable ally. A temporary gun object
is built from the weapon definition and fired from the event location plus an optional offset. Nothing
happens if no ally is within range.

## Parameters
`weapon` (Weapon ID)
: The gun to fire.

`range` (Double, default `10.0`)
: The aim/search range. For a `laser` gun, the gun's own range is used instead.

`offset` (Vector, default `0,0,0`)
: Muzzle offset from the event location.

## Example
```yaml
on-update:
  cooldown: 40
  modules:
    shoot:
      weapon: FireballLauncher
      range: 15
```
