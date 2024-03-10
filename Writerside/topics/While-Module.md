# While Module

## Description
The while module is a module that allow you to call submodules while the `condition` is `true`.

## Parameters
- `condition`: The condition to be checked. (it must return a boolean value)

## Example
The following example will broadcast "Hello :)" and damage the entity while the entity is alive.

> The most util use case for this module is to create a variable storing the loop status and use it in the condition.
{style="note"}

```yaml
mob:
  on-spawn:
    while:
      condition: "{entity_health} > 0"
      broadcast: "Hello :)"
      damage: 1
```
