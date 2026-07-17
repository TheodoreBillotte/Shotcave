# On Pickup Event

Registry key: `on-pickup` &middot; Class: `OnPickupPlayerModule`

## Description
Triggered when a player picks up a collectible (ammo, health, money, key…). Runs its nested modules in
the player's context.

## Variables
| Variable | Type | Writable | Description |
|----------|------|----------|-------------|
| `event_item` | String | No | The collectible ID that was picked up. |
| `event_amount` | Integer | No | The amount collected. |
| `event_cancel` | Boolean | Yes | Set to `true` to cancel the pickup. |

## Example
```yaml
on-pickup:
  if:
    condition: '"{event_item}" == "money"'
    then:
      broadcast: "+{event_amount} gems"
```
