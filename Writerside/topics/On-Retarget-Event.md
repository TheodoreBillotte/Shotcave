# On Retarget Event

## Description
This event is triggered when the mob retargets another entity.
You can use this event to customize the mob's behavior when it retargets.

## Variables
There are specific variables for this event that you can use to customize the mob's behavior.
You can access the target variables to get information about the entity that the mob is targeting.

> See [Variables](Variables.md#mob-variables) for more information.
> 
> But you must use the `target` prefix instead of the `entity` prefix to access the target's variables.
> {style="note"}

| Variable Name    | Type    | Description                                 |
|------------------|---------|---------------------------------------------|
| **event_cancel** | Boolean | **True** if the event is **canceled**.      |

## Example
```yaml
mob:
  properties: ...
  on-retarget:
     action: ...
     broadcast: "{entity_name} retargeted {target_name}!"
```
