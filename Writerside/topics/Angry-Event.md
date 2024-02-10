# Angry Event

## Description
This event is triggered when the mob is angry, the mob is set as angry when it takes damage.
You can use this event to customize the mob's behavior when it is angry.

While the mob is not angry, the mob will not attack other entities, and it will not move.

> This "Event" is not a real event, it's a more meta event that's merged with branches because inside of it, you can call other events or branches.
> 
> This event call action when the mob is triggered as angry.
> After that, it relays all events to the nested modules if the mob is angry.
{style="note"}

## Variables
There is no specific variable for this event.

## Example
```yaml
mob:
  properties: ...
  angry:
    action: ...
    broadcast: "{entity_name} just been triggered as angry!"
    branch:
      action1: ...
      action2: ...
    on-nearby-player: # This event is triggered when a player is nearby the mob
                      # And the mob is angry
      range: 10    # 10 blocks radius
      cooldown: 20 # 20 ticks = 1 second
      action: ...
      broadcast: "{entity_name} is near {player_name}!"
      branch:
        action1: ...
        action2: ...
```