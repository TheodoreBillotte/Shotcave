# Gravity Action

Class: `GravityEntityModule`

> This module exists in the code but is **not registered** with a YAML key in the current build, so it
> cannot be used from configuration yet. It is documented here for completeness and for
> [API](API.md) users who register it themselves.
> {style="warning"}

## Description
Sets whether the current living entity is affected by gravity.

## Parameters
`gravity` (Double)
: The gravity value applied to the entity.

## Example
```yaml
# Only usable if registered through the API under a custom key.
on-spawn:
  gravity:
    gravity: 0
```
