# Fire Trail Action

Registry key: `fire-trail` &middot; Class: `FireTrailEntityModule`

## Description
Leaves a trail of fire behind a moving mob. On each update, if the mob stands on a solid block with air
at its feet, that block is set to fire. The oldest fire block is cleared once the trail exceeds
`max-fire-trail`, and the whole trail is cleaned up when the mob dies.

## Parameters
`max-fire-trail` (Integer, default `10`)
: The maximum number of fire blocks kept in the trail at once.

## Example
```yaml
modules:
  fire-trail:
    max-fire-trail: 15
```

> This module manages itself across spawn, update and death; attach it directly under `modules` so its
> update handler is registered.
> {style="note"}
