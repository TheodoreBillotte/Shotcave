# For All Entities Module

## Description
The all entities for loop is a for loop that will call the submodules for each entities in the game.

## Parameters
There are no specific parameters for this event.

## Variables
There are specific variables for this event that you can use to customize the mob's behavior.
You can access the entity variables to get information about the entities.

> See [Variables](Variables.md#mob-variables) for more information.
> 
> But you must use the `target` prefix instead of the `entity` prefix to access the victim's variables.
> {style="note"}

## Example
The following example will broadcast "Hello :)" to each entities.
```yaml
mob:
  on-spawn:
    for:
      type: all_entities
      broadcast: "Hello {target_name} :)"
```