# `mobs.yml` Documentation

> _Documentation generated using [ChatGPT](https://chat.openai.com/). Has been reviewed by a human, but may contain inaccurate info._

The `mobs.yml` file is used in the context of a Minecraft Roguelike plugin to define various types of mobs (entities) that can appear in the game. Each mob has specific attributes like health, damage, speed, and loot drops. This documentation will explain the format and available options in the `mobs.yml` file.

## Table of contents
- [`mobs.yml` Documentation](#-mobsyml--documentation)
    * [General Structure](#general-structure)
        + [Example](#example)
    * [Attributes](#attributes)
    * [Equipment](#equipment)
    * [Example:](#example--1)

<small><i><a href='http://ecotrust-canada.github.io/markdown-toc/'>Table of contents generated with markdown-toc</a></i></small>

## General Structure

The `mobs.yml` file follows the YAML format. Each mob is defined under a unique name, and its attributes are specified using key-value pairs.

### Example

```yaml
MobName:
  attribute1: value
  attribute2: value
  ...
```

## Attributes

The following attributes can be defined for each mob:

1. `hp`: (Integer) Represents the mob's health points (hit points). It determines how much damage the mob can take before being defeated.

2. `name`: (String) Sets the display name of the mob. It will appear as the name above the mob's head when it's in-game.

3. `damage`: (Integer) Specifies the damage dealt by the mob when it attacks a player or another entity.

4. `speed`: (Double) Determines the movement speed of the mob. Higher values make the mob faster.

5. `xp`: (Integer) Represents the amount of experience points granted to the player when they defeat this mob.

6. `knockback`: (Double) Defines the knockback resistance of the mob. Lower values make the mob harder to knock back.

7. `entity-type`: (String) Specifies the Minecraft entity type for the mob. This determines the appearance and behavior of the mob.

8. `is-mean`: (Boolean) Indicates whether the mob is an enemy (hostile) or not. True means it's an enemy, and False means it's not hostile.

9. `loot-id`: (String) Specifies the loot table ID for the mob, defined in `loots.yml`. This defines the items that the mob drops upon defeat.

10. `mob-life-duration`: (Integer) Sets the lifespan of the mob in ticks (20 ticks = 1 second). The mob will disappear after this duration.

11. `enemy-class`: (String) Specifies a custom enemy class for the mob. This can be used to differentiate specific enemy types.

12. `death-spawn`: (Dictionary) Defines another mob that spawns upon the death of the current mob. Useful for creating spawners.

## Equipment

The `equipment` section allows mobs to spawn with specific items equipped. It contains various slots for equipment like `main`, `offhand`, `helmet`, `chestplate`, `leggings`, and `boots`. Each slot can hold an item of different types:

- `type: ITEM`: Represents an item the mob will hold, like a weapon or a torch.
    - `material`: (String) Specifies the material of the item, e.g., "STONE_PICKAXE" or "TORCH".

- `type: ARMOR`: Represents a piece of armor the mob will wear.
    - `armor-type`: (String) Specifies the type of armor, e.g., "MinerHead" or "RookieBoots".

- `type: WEAPON`: Represents a weapon the mob will use in combat.
    - `weapon-type`: (String) Specifies the type of weapon, e.g., "Knife".

For a complete list of all the types of equipment, see Loot Entry in [lootYml.md](lootYml.md).

## Example:

```yaml
MobName:
  hp: 20
  name: "My Custom Mob"
  damage: 5
  speed: 1.5
  xp: 15
  entity-type: ZOMBIE
  is-mean: true
  loot-id: my-custom-loot-table
  equipment:
    main:
      type: ITEM
      material: STONE_SWORD
    helmet:
      type: ARMOR
      armor-type: CustomHelmet
```

In this example, a custom mob named "My Custom Mob" is defined. It is a hostile zombie with 20 health points, dealing 5 damage, moving at 1.5 speed, and dropping 15 experience points when defeated. The mob is equipped with a stone sword as its main hand item and a custom helmet as its armor.

Make sure to follow this format when creating and customizing mobs in the `mobs.yml` file to add more diversity and challenge to your Minecraft Roguelike experience.