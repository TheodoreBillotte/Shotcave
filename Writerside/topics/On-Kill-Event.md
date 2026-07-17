# On Kill Event

Registry key: `on-kill` &middot; Class: `OnKillPlayerModule`

## Description
Triggered when a player kills a living entity. Runs its nested modules in the player's context.

## Variables
| Variable | Type | Description |
|----------|------|-------------|
| `victim_*` | (prefix) | The killed entity, under the `victim_` [prefix](Variables.md#prefixed-variables). |
| `event_reason` | String | The damage reason that caused the kill. |

## Example
```yaml
on-kill:
  if:
    condition: '{victim_boss}'
    then:
      broadcast: "{player_name} slew the boss!"
```
