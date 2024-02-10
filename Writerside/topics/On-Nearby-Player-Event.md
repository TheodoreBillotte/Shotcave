# On Nearby Player Event

## Description
This event is triggered when a player is nearby the mob.
You can use this event to customize the mob's behavior when a player is nearby.

## Parameters
This event takes a `range` parameter that specifies the radius in which the event is triggered.

This event also takes a `cooldown` parameter that specifies the number of ticks before the event is triggered.

> The `range` parameter must be a **decimal greater than 0** and can't be set as a literal value.
> 
> The `cooldown` parameter must be an **integer greater than 0** and can't be set as a literal value.
> 
> `range: "10 * 5"` is a literal value and will not work. (same for `cooldown` parameter)
> 
> `range: 0.5` is a valid value.
> {style="warning"}

## Variables
There are specific variables for this event that you can use to customize the mob's behavior.
You can access the player variables to get information about the player that is nearby.

> See [Variables](Variables.md#mob-variables) for more information.
> 
> But you must use the `player` prefix instead of the `entity` prefix to access the player's variables.
> {style="note"}

## Example
```yaml
mob:
  properties: ...
  on-nearby-player:
    range: 10    # 10 blocks radius
    cooldown: 20 # 20 ticks = 1 second
    action: ...
    broadcast: "{entity_name} is near {player_name}!"
    branch:
      action1: ...
      action2: ...
```
