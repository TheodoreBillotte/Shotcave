# Color Action

Registry key: `color` &middot; Class: `ColorableEntityModule`

## Description
Sets the dye colour of a `Colorable` entity such as a sheep. For an entity event it colours the event
entity; for a bullet event it colours the bullet's shooter. Non-colourable entities are ignored.

## Parameters
`color` (DyeColor)
: The dye colour to apply. If unset, nothing happens.

## Example
```yaml
on-spawn:
  color: RED
```

> The runtime key is `color` (not `colorable`).
> {style="note"}
