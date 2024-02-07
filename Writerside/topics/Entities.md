# Entities

For the entities in the game, the `entities.yml` file is used to define the attributes and behavior of mobs. 
This file is located in the `plugins/Shotcave` directory. It allows you to customize the mobs' 
health, damage, speed, and other attributes, as well as their equipment and loot drops.

You can also fully customize the mob behavior with a complete scripting system in a YAML file that works like a programming language, 
but simplified, with only needed events and actions.

> using the API, you can create your own events and actions to modify the game as you wish.
{style="note"}

## General Structure

The `entities.yml` file follows the YAML format. Each mob is defined under a unique name, and its attributes are specified using key-value pairs.
You can also define events and actions for each mob to customize its behavior.

### Example

```yaml
MobName:
  attribute1: value
  attribute2: value
  event:
    action: value
    branch:
        action1: value
        action2: value
```

## Attributes

The following attributes can be defined for each mob:

`hp` (Integer)
: Represents the mob's health points (hit points). It determines how much damage the mob can take before being defeated.

`name` (String)
: Sets the display name of the mob. It will appear as the name above the mob's head when it's in-game.

`damage` (Integer)
: Specifies the damage dealt by the mob when it attacks a player or another entity.

`speed` (Double)
: Determines the movement speed of the mob. Higher values make the mob faster.

`knockback` (Double)
: Defines the knockback resistance of the mob. Lower values make the mob harder to knock back.

`entity-type` (String)
: Specifies the Minecraft entity type for the mob. This determines the appearance and behavior of the mob.

`is-enemy` (Boolean)
: Indicates whether the mob is an enemy (hostile) or not. True means it's an enemy, and False means it's not hostile.

`loot-id` (String)
: Specifies the loot table ID for the mob, defined in `loots.yml`. This defines the items that the mob drops upon defeat.

## Modules

Modules are like blocks that you can nest inside each others to work as a programming language.

> For more information, see [Entity Modules](Entity-Module.md).
{style="note"}
