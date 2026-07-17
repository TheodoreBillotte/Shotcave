# Drop Action

Registry key: `drop` &middot; Class: `DropModule`

## Description
Rolls a [loot table](Loot-Tables.md) and drops the result at the event location.

## Parameters
`drop` (Loot table ID)
: The loot table to roll. If the ID is unknown, nothing happens.

## Example
```yaml
on-death:
  drop: random-collectible
```

The value is usually given as a scalar, but it accepts a [variable](Variables.md) too.
