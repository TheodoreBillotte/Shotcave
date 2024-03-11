# For Module

## Description
The for module is a module that allows you to call submodules multiple times.

## Parameters
- `type`: The type of the for loop. (see [types](#types))

> Check the [Types](#types) section for more information about the types.
> {style="note"}

## Example
The following example will broadcast "Hello :)" 5 times.
```yaml
mob:
  on-spawn:
    for:
      type: range # The type of the for loop
      range: 5
      broadcast: "Hello :)"
```

## Types
[**Range**](For-Range-Module.md)
:  The range for loop is a for loop that will call the submodules for each number in the range.

[**Nearby Players**](For-Nearby-Players-Module.md)
:  The nearby players for loop is a for loop that will call the submodules for each nearby player.

[**Nearby Entities**](For-Nearby-Entities-Module.md)
:  The nearby entities for loop is a for loop that will call the submodules for each nearby entity.

[**Nearby Allies**](For-Nearby-Allies-Module.md)
:  The nearby allies for loop is a for loop that will call the submodules for each nearby ally.

[**Nearby Enemies**](For-Nearby-Enemies-Module.md)
:  The nearby enemies for loop is a for loop that will call the submodules for each nearby enemy.

[**All Players**](For-All-Players-Module.md)
:  The all players for loop is a for loop that will call the submodules for each player.

[**All Entities**](For-All-Entities-Module.md)
:  The all entities for loop is a for loop that will call the submodules for each entity.

[**All Allies**](For-All-Allies-Module.md)
:  The all allies for loop is a for loop that will call the submodules for each ally.

[**All Enemies**](For-All-Enemies-Module.md)
:  The all enemies for loop is a for loop that will call the submodules for each enemy.
