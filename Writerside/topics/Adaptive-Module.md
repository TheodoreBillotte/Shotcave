# Adaptive Action

Registry key: `adaptive` &middot; Class: `AdaptiveEntityModule`

## Description
Scales a living entity's stats by the number of players in the game, making mobs tougher in larger
teams. The bonus is applied per extra player (players beyond the first).

Each stat is a **percentage** added per extra player. With `hp: 20` and 3 players, a mob gains
`20% × 2 = 40%` extra maximum health.

## Parameters
`hp` (Double, default `0`)
: Percent maximum-health (and current health) added per extra player.

`damage` (Double, default `0`)
: Percent damage added per extra player.

`speed` (Double, default `0`)
: Percent speed added per extra player.

## Example
```yaml
on-spawn:
  adaptive:
    hp: 25
    damage: 10
```

> Run this once (for example on spawn). Running it repeatedly compounds the bonus each time.
> {style="warning"}
