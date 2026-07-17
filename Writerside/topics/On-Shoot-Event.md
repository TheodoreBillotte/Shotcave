# On Shoot Event

Registry key: `on-shoot` &middot; Class: `OnShootBulletModule`

## Description
Triggered when a bullet is created and fired. Runs its nested modules in the bullet's context. This is
the effective meaning of `on-shoot` in configuration.

## Variables
This event exposes no extra local variables. The bullet's own variables (`bullet_*`, `shooter_*`, and
the weapon/bullet `properties`) are available.

## Example
```yaml
# bullets.yml
on-shoot:
  var:
    name: "shoot-hue"
    value: "0"
```
