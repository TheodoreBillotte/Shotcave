# On Drop Event

Registry key: `on-drop` &middot; Class: `OnDropPlayerModule`

## Description
Triggered when a player drops an item. Runs its nested modules in the player's context.

## Variables
| Variable | Type | Writable | Description |
|----------|------|----------|-------------|
| `event_item` | String | No | The name of the dropped item. |
| `event_cancel` | Boolean | Yes | Intended to cancel the drop. |

> The wrapper copies `event_cancel` back to the event, but the event's caller ignores cancellation in
> the current build, so cancelling a drop may have no effect.
> {style="warning"}

## Example
```yaml
on-drop:
  broadcast: "{player_name} dropped {event_item}"
```
