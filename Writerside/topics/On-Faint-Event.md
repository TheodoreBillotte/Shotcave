# On Faint Event

Registry key: `on-faint` &middot; Class: `OnFaintPlayerModule`

## Description
Triggered when a player faints (loses all their health but can still be revived). Runs its nested
modules in the player's context. The event fires after the player has already fainted.

## Variables
This event exposes no extra variables. The player's own variables are available.

## Example
```yaml
on-faint:
  broadcast: "A teammate is down — revive them!"
```
