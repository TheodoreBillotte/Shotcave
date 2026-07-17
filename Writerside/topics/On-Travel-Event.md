# On Travel Event

Registry key: `on-travel` &middot; Class: `OnTravelBulletModule`

## Description
Triggered repeatedly as a bullet travels, once for every `distance` blocks covered. Runs its nested
modules in the bullet's context.

## Parameters
`distance` (Double, default `0`)
: The travel interval, in blocks, between triggers.

`modules` (Section)
: The modules executed at each interval.

## Variables
The bullet's variables are available, plus the internal `travelled-distance` and `remaining-distance`
counters.

## Example
```yaml
# bullets.yml
on-travel:
  distance: 1
  modules:
    hsv:
      hue: "{shoot-hue}"
      saturation: 1
      value: 1
```

> Give `distance` a value greater than `0`; `0` causes modulo-by-zero behavior. Multiple `on-travel`
> wrappers share the same counters and can interfere with each other.
> {style="warning"}
