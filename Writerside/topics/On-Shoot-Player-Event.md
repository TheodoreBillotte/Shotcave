# On Shoot (Player) Event

Class: `OnShootPlayerModule`

> **Not reachable by the `on-shoot` key.** Both this player module and the bullet
> [On Shoot](On-Shoot-Event.md) module register under `on-shoot`, and the bullet one is registered
> last, so it wins. In the current build, `on-shoot` in configuration means the **bullet** shoot event.
> This page documents the player module for completeness.
> {style="warning"}

## Description
Intended to trigger when a player shoots a gun, running its nested modules in the player's context.

## Variables
The fired gun is exposed under the `gun_` prefix (`gun_name`, `gun_damage`, `gun_cooldown`, …).

## Example
```yaml
# Would require registering this module under a distinct key via the API.
on-player-shoot:
  broadcast: "{player_name} fired {gun_name}"
```
