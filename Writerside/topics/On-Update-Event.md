# On Update Event

## Description
This event is triggered every `cooldown` ticks.
You can use this event to customize mob's behavior every `cooldown` ticks.

## Parameters
This event takes a `cooldown` parameter that specifies the number of ticks before the event is triggered.

> The `cooldown` parameter must be an integer greater than 0 and can't be set as a literal value.
> 
> `cooldown: "20 * 5"` is a literal value and will not work.
> {style="warning"}

## Variables
There is no specific variable for this event.
But you can use the mob's variables to customize its behavior.

> See [Variables](Variables.md) for more information.
> {style="note"}

## Example
```yaml
mob:
  properties: ...
  on-update:
    cooldown: 20 # 20 ticks = 1 second
    action: ...
    branch:
      action1: ...
      action2: ...
```
