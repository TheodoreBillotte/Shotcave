# On Buy Event

Registry key: `on-buy` &middot; Class: `OnBuyPlayerModule`

## Description
Triggered when a player buys an item from a shop. Runs its nested modules in the player's context. The
purchase can be cancelled.

## Variables
| Variable | Type | Writable | Description |
|----------|------|----------|-------------|
| `event_item` | String | No | The name of the item being bought. |
| `event_price` | Integer | Yes | The price of the item. |
| `event_cancel` | Boolean | Yes | Set to `true` to cancel the purchase. |

## Example
```yaml
on-buy:
  if:
    condition: "{event_price} > {game_money}"
    then:
      var:
        name: event_cancel
        value: true
```
