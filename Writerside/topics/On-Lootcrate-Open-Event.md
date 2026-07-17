# On Open Event (Loot Crate)

Registry key: `on-open` &middot; Class: `OnLootCrateOpenModule`

## Description
Triggered when a [loot crate](Loot-Crates.md) is opened. Runs its nested modules in the crate's context.
This is the **crate-side** event (attached to the crate in `lootcrates.yml`). For the player-side event
see [On Open Crate](On-Open-Crate-Event.md).

## Variables
| Variable | Type | Writable | Description |
|----------|------|----------|-------------|
| `opener_*` | (prefix) | No | The entity opening the crate. |
| `event_cancel` | Boolean | Yes | Set to `true` to cancel the opening. |
| `event_should_loot` | Boolean | Yes | Whether the crate should drop its loot. |

## Example
```yaml
# lootcrates.yml
modules:
  on-open:
    spawn:
      mob-id: BeeSmall
      amount: 3
```
