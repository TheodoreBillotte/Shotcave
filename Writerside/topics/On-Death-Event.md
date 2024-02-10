# On Death Event

## Description
This event is triggered when the mob dies.
You can use this event to customize the mob's behavior when it dies.

## Variables
There is no specific variable for this event.
But you can use the mob's variables to customize its behavior.

> See [Variables](Variables.md) for more information.
{style="note"}

## Example
```yaml
mob:
  properties: ...
  on-death:
    action: ...
    branch:
      action1: ...
      action2: ...
```