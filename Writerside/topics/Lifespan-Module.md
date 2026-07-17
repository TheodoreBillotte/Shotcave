# Lifespan Action

Registry key: `lifespan` &middot; Class: `LifespanEntityModule`

## Description
Gives the current configurable entity a limited lifespan, shows a floating countdown above it, and
removes it when the time runs out. Commonly used for summoned allies.

If the entity is a summoned ally, its summoner's armor `summon-life-duration` bonus is added to the
configured lifespan.

## Parameters
`lifespan` (Integer, default `100`)
: The lifespan in ticks (20 ticks = 1 second).

## Example
```yaml
on-spawn:
  lifespan: 200   # 10 seconds
```
