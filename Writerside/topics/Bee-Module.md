# Bee Action

Registry key: `bee` &middot; Class: `BeeEntityModule`

## Description
Configures a `Bee` entity and keeps it hostile toward allies. On spawn it clears the bee's flower and
hive and applies the flags below; on retarget and on every update it redirects the bee to the nearest
attackable ally (rather than a player). Only affects `Bee` entities.

## Parameters
`anger` (Boolean, default `true`)
: Whether the bee spawns angry (permanently aggravated).

`hive` (Boolean, default `false`)
: Whether the bee is allowed to enter a hive. When `false`, it never can.

`sting` (Boolean, default `true`)
: The bee's "has stung" state.

`nectar` (Boolean, default `true`)
: The bee's "has nectar" state.

## Example
```yaml
modules:
  bee:
    anger: true
    hive: false
```

> Attach `bee` directly under `modules`. Nesting it inside `on-spawn` prevents its update handler from
> being registered.
> {style="note"}
