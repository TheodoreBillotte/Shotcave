# On Expire Event

Registry key: `on-expire` &middot; Class: `OnExpireBulletModule`

## Description
Triggered when a bullet reaches the end of its range and expires. Runs its nested modules in the
bullet's context.

In the current build this is emitted for laser-range expiry, not for every projectile removal.

## Variables
This event exposes no extra local variables. The bullet's own variables are available.

## Example
```yaml
# bullets.yml
on-expire:
  explosion:
    range: 2
    damage: 4
```
