# Configuration files

> For this plugin, we use a lot of YAML configuration files, which makes it easy to customize the game as needed, even without prior knowledge of the codebase.
> {style="note"}

## We made configuration files for:

[**Games**](Games.md)
: To configure properties of a game, like the world to spawn the dungeon in, the dungeon size, the levels that should spawn in the dungeon, the default equipment, and many more properties.

[**Levels**](Levels.md)
: With configurable generation parameters, like the blocks and rooms used during level generation and the enemies to spawn.

[**Entities**](Entities.md)
: With configurable properties for the entity, like entity type, max HP, damage dealt, loot table, armor and equipment, custom entity class (for example, Mother Spiders spawn baby spiders on death) and many others properties for entity customization.

[**Weapons**](Weapons.md)
: Projectile type, max ammo, damage, cooldown, range, weapon item and previously mentioned properties.

[**Armors**](Armors.md)
: Item type, all the default minecraft properties like defense, speed, health. In addition, other bonus stats like damage boost, cooldown reduction...

[**Loot tables**](API.md)
: Configurable items and their probability. Every item can either have a probability of dropping or a weight, depending on the randomization type.

[**Loot crates**](API.md)
: The block, the loot table used for it, the crate type if it spawn entities and the sounds that are played on block break.
