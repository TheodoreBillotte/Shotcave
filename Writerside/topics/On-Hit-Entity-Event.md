# On Hit Entity Event

Registry key: `on-hit-entity` &middot; Class: `OnHitEntityBulletModule`

## Description
Triggered when a bullet hits an entity. Runs its nested modules in the bullet's context and exposes the
hit entity.

## Variables
| Variable | Type | Description |
|----------|------|-------------|
| `victim_*` | (prefix) | The hit entity, under the `victim_` [prefix](Variables.md#prefixed-variables). |

## Example
```yaml
# bullets.yml — chain lightning
on-hit-entity:
  ricochet:
    victim: "{victim_uuid}"
    ricochets: 6
    range: 3
    damage: 5
```
