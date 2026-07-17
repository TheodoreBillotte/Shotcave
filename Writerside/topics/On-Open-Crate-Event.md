# On Open Crate Event

Registry key: `on-open-crate` &middot; Class: `OnOpenCratePlayerModule`

## Description
Triggered when a player opens a [loot crate](Loot-Crates.md). Runs its nested modules in the player's
context.

This is the **player-side** event. For behavior attached to the crate itself, see the crate
[On Open](On-Lootcrate-Open-Event.md) event.

## Variables
| Variable | Type | Description |
|----------|------|-------------|
| `event_crate_*` | (prefix) | The opened crate, under the `event_crate_` prefix. |
| `event_loot_table_id` | String | The crate's loot table ID. |

## Example
```yaml
on-open-crate:
  broadcast: "{player_name} opened a crate"
```
