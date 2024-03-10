# For Module

## Description
The for module is a module that allow you to call submodules multiple times.

## Parameters
- `type`: The type of the for loop. (see [types](#types))

> Check the [Types](#types) section for more informations about the types.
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
:  The nearby players for loop is a for loop that will call the submodules for each nearby players.

[**Nearby Entities**](For-Nearby-Entities-Module.md)
:  The nearby entities for loop is a for loop that will call the submodules for each nearby entities.

[**Nearby Allies**](For-Nearby-Allies-Module.md)
:  The nearby allies for loop is a for loop that will call the submodules for each nearby allies.

[**Nearby Enemies**](For-Nearby-Enemies-Module.md)
:  The nearby enemies for loop is a for loop that will call the submodules for each nearby enemies.

[**All Players**](For-All-Players-Module.md)
:  The all players for loop is a for loop that will call the submodules for each players.

[**All Entities**](For-All-Entities-Module.md)
:  The all entities for loop is a for loop that will call the submodules for each entities.

[**All Allies**](For-All-Allies-Module.md)
:  The all allies for loop is a for loop that will call the submodules for each allies.

[**All Enemies**](For-All-Enemies-Module.md)
:  The all enemies for loop is a for loop that will call the submodules for each enemies.

