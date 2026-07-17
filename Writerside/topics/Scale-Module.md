# Scale Action

Class: `ScaleEntityModule`

> This module exists in the code but is **not registered** with a YAML key in the current build, so it
> cannot be used from configuration yet. It is documented here for completeness and for
> [API](API.md) users who register it themselves. To resize `Slime`/`Phantom` mobs from configuration,
> use [`size`](Size-Module.md) instead.
> {style="warning"}

## Description
Sets the body scale of the event's living entity.

## Parameters
`scale` (Double, default `1.0`)
: The new scale.

## Example
```yaml
# Only usable if registered through the API under a custom key.
on-spawn:
  scale:
    scale: 1.5
```
