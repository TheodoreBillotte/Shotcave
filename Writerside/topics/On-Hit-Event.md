# On Hit Event

Registry key: `on-hit` &middot; Class: `OnHitBulletModule`

## Description
Triggered when a bullet hits anything — an entity or a block. Runs its nested modules in the bullet's
context.

For hits specific to entities or blocks, use [On Hit Entity](On-Hit-Entity-Event.md) or
[On Hit Block](On-Hit-Block-Event.md).

## Variables
This event exposes no hit-specific local variables. The bullet's own variables are available.

## Example
```yaml
# bullets.yml
on-hit:
  sound:
    sound: ENTITY_ARROW_HIT
```
