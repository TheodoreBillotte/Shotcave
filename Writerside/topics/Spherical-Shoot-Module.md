# Spherical Shoot Action

Registry key: `spherical-shoot` &middot; Class: `SphericalShootModule`

## Description
Fires a [weapon](Weapons.md) in random directions distributed across a sphere (a scatter burst). A
nearest ally must be within range for the burst to fire.

## Parameters
`weapon` (Weapon ID)
: The gun to fire.

`range` (Double, default `10.0`)
: The aim/gate range. For a `laser` gun, the gun's own range is used instead.

`rays` (Integer, default `8`)
: The number of shots fired in random (Gaussian) directions.

`offset` (Vector, default `0,0,0`)
: Muzzle offset from the event location.

## Example
```yaml
on-death:
  spherical-shoot:
    weapon: Darter
    rays: 20
```
