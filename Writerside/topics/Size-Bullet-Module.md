# Bullet Size Action

Class: `SizeBulletModule`

> This module exists in the code but is **not registered** with a YAML key in the current build (the
> `size` key maps to the entity [Size](Size-Module.md) action). It is documented for completeness and
> for [API](API.md) users who register it themselves.
> {style="warning"}

## Description
Sets the particle size of a laser bullet's trail. Only affects a `LaserBullet`.

## Parameters
`size` (Float, default `1`)
: The particle size.

## Example
```yaml
# Only usable if registered through the API under a custom key.
on-shoot:
  bullet-size:
    size: 0.5
```
