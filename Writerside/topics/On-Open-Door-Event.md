# On Open Door Event

Registry key: `on-open-door` &middot; Class: `OnOpenDoorPlayerModule`

## Description
Triggered when a player opens a (locked) door. Runs its nested modules in the player's context. The
event fires after the door has been opened.

## Variables
This event exposes no extra variables. The player's own variables are available.

## Example
```yaml
on-open-door:
  sound:
    sound: BLOCK_IRON_DOOR_OPEN
```
