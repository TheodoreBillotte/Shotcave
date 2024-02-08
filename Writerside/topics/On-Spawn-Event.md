# On Spawn Event

## Description
This event is Triggered when a mob spawns in the game.
You can use this event to customize the mob's behavior when it spawns.

## Variables
There is no specific variable for this event.
But you can use the mob's variables to customize its behavior.

> See [Variables](Variables.md) for more information.
{style="note"}

## Example
```yaml
mob:
   properties: ...
   on-spawn:
      action: ...
      branch:
         action1: ...
         action2: ...
```