# On Damaged Event

## Description
This event is triggered when the mob is damaged.
You can use this event to customize the mob's behavior when it takes damage.

## Variables
There are specific variables for this event that you can use to customize the mob's behavior.
You can access the damager variables to get information about the entity that damaged the mob.

> See [Variables](Variables.md#mob-variables) for more information.
> 
> But you must use the `damager` prefix instead of the `entity` prefix to access the damager's variables.
> {style="note"}

| Variable Name    | Type    | Description                                 |
|------------------|---------|---------------------------------------------|
| **event_damage** | Integer | The **amount of damage** the mob has taken. |
| **event_reason** | String  | The **reason** for the damage.              |
| **event_cancel** | Boolean | **True** if the event is **canceled**.      |

### Reasons

The `event_reason` variable can have the following values:

| Reason              | Description                                                   |
|---------------------|---------------------------------------------------------------|
| **MELEE**           | The mob was damaged by a **melee** attack.                    |
| **MELEE_WEAK**      | The mob was damaged by a **weak** melee attack.               |
| **ENTITY_MELEE**    | The mob was damaged by an **entity's** melee attack.          |
| **RAYCAST**         | The mob was damaged by a weapon **raycast** (laser) attack.   |
| **PROJECTILE**      | The mob was damaged by a **projectile** attack.               |
| **EXPLOSION**       | The mob was damaged by an **explosion**.                      |
| **NATURAL**         | The mob was damaged by **natural** causes. (like fall damage) |
| **FIRE**            | The mob was damaged by **fire**.                              |
| **FROST**           | The mob was damaged by **frost**.                             |
| **POISON**          | The mob was damaged by **poison**.                            |
| **THORNS**          | The mob was damaged by **thorns**.                            |
| **PASSENGER_DEATH** | The mob was damaged by the **death** of a **passenger**.      |
| **MODULE**          | The mob was damaged by a **module** behavior.                 |
| **CUSTOM**          | The mob was damaged by a **custom** behavior.                 |
| **UNKNOWN**         | The reason for the damage is **unknown**.                     |

## Example
```yaml
mob:
   properties: ...
   on-damaged:
      action: ...
      if:
        condition: '{event_damage} > 5 && {event_reason} == "MELEE"'
        then:
          broadcast: "{entity_name} was damaged by {damager_name}!"
        else:
          action: ...
```
