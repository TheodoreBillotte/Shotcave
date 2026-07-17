# Add Custom Effect Action

Registry key: `add-custom-effect` &middot; Class: `AddCustomEffectEntityModule`

## Description
Applies one or more Shotcave [chemistry effects](Chemistry.md) to the event's living entity. The source
of the effect is the affected entity itself.

## Parameters
The module section is a map of effect ID to duration:

`<effect-id>` (Integer, duration in ticks)
: A [custom effect](Chemistry.md) name and how long it lasts.

## Example
```yaml
on-damaged:
  add-custom-effect:
    frost: 200
    poison: 100
```
