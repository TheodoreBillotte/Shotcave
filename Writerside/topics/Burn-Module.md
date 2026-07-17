# Burn Action

Registry key: `burn` &middot; Class: `BurnEntityModule`

## Description
Sets the event's living entity on fire for a number of ticks. Non-positive values do nothing.

## Parameters
`burn` (Integer)
: The burning time in ticks. Must be greater than `0` to have an effect.

## Example
```yaml
# chemistry/effects.yml
on-tick:
  burn: 25
```
