# On Damage Player Event

## Description
This event is triggered when the mob damages a player.
You can use this event to customize the mob's behavior when it damages a player.

## Variables
There are specific variables for this event that you can use to customize the mob's behavior.
You can access the damager variables to get information about the entity that damaged the mob.

> See [Variables](Variables.md#mob-variables) for more information.
> 
> But you must use the `victim` prefix instead of the `entity` prefix to access the victim's variables.
> {style="note"}

| Variable Name    | Type    | Description                                 |
|------------------|---------|---------------------------------------------|
| **event_damage** | Integer | The **amount of damage** the mob has dealt. |
| **event_cancel** | Boolean | **True** if the event is **canceled**.      |

## Example
```yaml
mob:
   properties: ...
   on-damage-player:
      action: ...
      if:
        condition: '{event_damage} > 5'
        then:
          broadcast: "{entity_name} damaged {victim_name}!"
        else:
          action: ...
```
