# For Nearby Entities Module

## Description
The nearby entities for loop is a for loop that will call the submodules for each nearby entities.

## Parameters
- `range`: The range around the entity where the entities will be detected. (default: 0)

## Variables
There are specific variables for this event that you can use to customize the mob's behavior.
You can access the nearby entity variables to get information about the nearby entities.

> See [Variables](Variables.md#mob-variables) for more information.
> 
> But you must use the `target` prefix instead of the `entity` prefix to access the victim's variables.
> {style="note"}

## Example
The following example will broadcast "Hello :)" to each nearby entities.
```yaml
mob:
  on-spawn:
    for:
      type: nearby_entities
      range: 5
      broadcast: "Hello {target_name} :)"
```
