# Bullets

The `bullets.yml` file defines **bullets**: the projectile logic fired by gun-type [weapons](Weapons.md)
(`laser` and `projectile`). A gun references a bullet by name through its `bullet:` key.

A bullet is intentionally lightweight: it holds a bag of free-form `properties` and a set of
[modules](Weapon-Module.md) driven by bullet events. This lets several weapons share one bullet while
overriding its numbers through their own `properties`.

This file is located in the `plugins/Shotcave` directory.

## General structure

```yaml
ricochet:
  properties:
    ricochets: 5
    range: 10
    particle-spacing: 0.5
    exclude-source: true
    damage: 5
  modules:
    on-hit-entity:
      ricochet:
        victim: "{victim_uuid}"
        ricochets: "{ricochets}"
        range: "{range}"
        particle-spacing: "{particle-spacing}"
        exclude-source: "{exclude-source}"
        damage: "{damage}"
```

The bundled file also ships `default` (an empty, plain bullet), `summoner` (spawns a mob on hit) and
`rainbow` (cycles its particle colour as it travels).

## Attributes

`properties` (Section, optional)
: Arbitrary key/value pairs. Every value becomes a [variable](Variables.md) readable as `{key}` inside
this bullet's modules. A weapon that fires the bullet can supply its own `properties` block to override
these numbers without editing the bullet.

`modules` (Section, optional)
: [Modules](Weapon-Module.md) attached to the bullet's lifecycle events.

## Bullet events

Bullets react through these event wrappers (see [Weapon Modules](Weapon-Module.md) for the full list
and their variables):

| Event | Fires when |
|-------|-----------|
| `on-shoot` | The bullet is created and fired. |
| `on-travel` | Every `distance` blocks travelled (has a `distance` parameter and nested `modules:`). |
| `on-hit` | The bullet hits anything. |
| `on-hit-entity` | The bullet hits an entity (adds `victim_*` variables). |
| `on-hit-block` | The bullet hits a block (adds `block_x/y/z/world/type`). |
| `on-expire` | The bullet reaches the end of its range (laser range expiry). |

### The rainbow bullet, explained

```yaml
rainbow:
  properties:
    change-rate: 0.1
  modules:
    on-shoot:
      var:
        name: "shoot-hue"
        value: "0"
    on-travel:
      distance: 1
      modules:
        var:
          name: "shoot-hue"
          value: "{shoot-hue} + {change-rate}"
        hsv:
          hue: "{shoot-hue}"
          saturation: 1
          value: 1
```

On firing it initialises a `shoot-hue` variable, then every block travelled it increments the hue and
recolours the trail with the [`hsv`](HSV-Module.md) action.

> `hsv` and `rgb` only affect a laser bullet's particle colour. See the
> [Actions reference](Actions.md) for details.
> {style="note"}
