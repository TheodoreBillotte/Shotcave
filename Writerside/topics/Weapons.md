# Weapons

The `weapons.yml` file defines every weapon in the game. A weapon has a **category** that decides how
it behaves, a set of shared combat stats, an item appearance, and optional [modules](Weapon-Module.md)
for custom behavior.

This file is located in the `plugins/Shotcave` directory.

> Weapons are referenced by their key from [loot tables](Loot-Tables.md) (`type: WEAPON`,
> `weapon-type: <key>`) and from a game's starting [equipment](Games.md).
> {style="note"}

## Categories

The `category` field selects the weapon class. It is **required**; an unknown value falls back to
`melee` and logs a warning.

<deflist>
<def title="laser">
A hitscan/ray gun. Fires a <a href="Bullets.md">bullet</a> instantly along a ray, drawing particles
between the shooter and the impact point. Supports <code>range</code>, particle styling and piercing.
</def>
<def title="projectile">
A gun that launches a real Minecraft entity (for example a snowball) as its projectile.
</def>
<def title="melee">
A close-range weapon. Damage, attack speed and knockback are applied as vanilla item attributes.
</def>
</deflist>

## Example

```yaml
TeslaGun:
  category: laser
  bullet: "ricochet"
  properties:
    ricochets: 6
    range: 3
    damage: 6
  max-ammo: 50
  damage: 6
  spread: 1
  cooldown: 8
  range: 10.0
  particle:
    type: ELECTRIC_SPARK
  range-randomness: 1.0
  item:
    material: IRON_HOE
  sound:
    shoot:
      name: "ENTITY_FIREWORK_ROCKET_BLAST"
      pitch: 1.9
      random-offset: 0.1
```

## Shared attributes

These are read for every category.

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `category` | String | *(required)* | `laser`, `projectile` or `melee`. |
| `damage` | Double | `5` | Damage per hit. |
| `knockback` | Double | `1` | Knockback applied on hit. |
| `cooldown` | Integer | `1` | Ticks between shots/swings. |
| `speed` | Double | `0` | Movement-speed modifier while held. |
| `attack-speed` | Double | `-1` | Vanilla attack speed (melee). |
| `sneak-speed` | Double | `0` | Movement-speed modifier while sneaking. |
| `knockback-resistance` | Double | `0` | Knockback resistance while held. |
| `scale` | Double | `0` | Entity scale modifier while held. |
| `step-height` | Double | `0` | Step height modifier while held. |
| `gravity` | Double | `0` | Gravity modifier while held. |
| `jump-strength` | Double | `0` | Jump strength modifier while held. |
| `burn-time` | Double | `0` | Burn-time modifier while held. |
| `reach` | Double | `0` | Block/entity reach modifier while held. |
| `elements` | List of String | *(empty)* | [Chemistry](Chemistry.md) elements applied on hit. |
| `effects` | Section | *(none)* | Custom [effects](Chemistry.md) applied on hit, as `<effect>: <duration>`. |
| `properties` | Section | *(none)* | Free-form values readable by [bullets](Bullets.md) and modules as `{key}`. |
| `lore` | List of String | *(none)* | Extra lore lines appended to the item. |
| `item` | Section | *(required)* | The item appearance (see below). |
| `sound` | Section | *(none)* | `shoot` and `no-ammo` sound definitions. |

### The `item` section

Describes the physical item, built by the shared item builder:

```yaml
item:
  material: DIAMOND_HOE
  name: "§bFrost Blaster"
  color:            # tint for leather-style items
    r: 0
    g: 149
    b: 233
  head-url: http://textures.minecraft.net/texture/...   # for PLAYER_HEAD
```

### The `sound` section

```yaml
sound:
  shoot:
    name: ITEM_CROSSBOW_SHOOT
    pitch: 1.4
    random-offset: 0.15
  no-ammo:
    name: BLOCK_IRON_DOOR_OPEN
    pitch: 2.0
```

## Gun attributes (`laser` and `projectile`)

In addition to the shared attributes:

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `bullet` | String | *(none)* | The [bullet](Bullets.md) definition fired by this gun. |
| `max-ammo` | Integer | `100` | Magazine size. |
| `ammo-per-shot` | Integer | `1` | Ammo consumed per shot. |
| `number-bullets` | Integer | `1` | Bullets fired per shot (shotgun spread). |
| `spread` | Double | `0` | Random angular spread, in degrees. |
| `burst-count` | Integer | `1` | Shots fired per trigger pull. |
| `burst-delay` | Integer | `5` | Ticks between burst shots. |
| `display-damage-per-sec` | Boolean | `false` | Show DPS instead of raw damage in the lore. |
| `decorators` | List | *(none)* | Extra particle decorators for the projectile trail. |

### Laser-only attributes

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `range` | Double | *(required)* | Maximum ray length, in blocks. |
| `range-randomness` | Double | `0` | Random variance added to `range`. |
| `bullet-speed` | Double | `0` | Travel speed; `0` is instant hitscan. |
| `piercing` | Double | `1` | How many entities the ray passes through. |
| `size` | Double | `0.2` | Ray hitbox size. |
| `particle.type` | Particle | `REDSTONE` | Trail particle. |
| `particle.spacing` | Double | `0.1` | Distance between trail particles. |
| `particle.size` | Double | `0.5` | Particle size. |
| `particle.color.r/g/b` | Integer | `50` | Trail colour channels. |

### Projectile-only attributes

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `projectile.type` | EntityType | `SNOWBALL` | The entity launched as the projectile. |
| `projectile.speed` | Double | `2` | Launch speed. |
| `projectile.item` | Section | *(none)* | Item appearance for the projectile, if applicable. |

> Weapon behavior can be extended with [modules](Weapon-Module.md) attached under a `modules:` key,
> and the projectile itself is configured through [Bullets](Bullets.md).
> {style="note"}
