# On Hit Block Event

Registry key: `on-hit-block` &middot; Class: `OnHitBlockBulletModule`

## Description
Triggered when a bullet hits a block. Runs its nested modules in the bullet's context and exposes the
hit block's coordinates and type.

## Variables
| Variable | Type | Description |
|----------|------|-------------|
| `block_x` | Integer | The block X coordinate. |
| `block_y` | Integer | The block Y coordinate. |
| `block_z` | Integer | The block Z coordinate. |
| `block_world` | String | The block's world name. |
| `block_type` | String | The block material. |

## Example
```yaml
# bullets.yml
on-hit-block:
  particle:
    type: BLOCK_CRACK
    count: 10
```
