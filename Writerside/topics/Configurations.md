# Configuration files

> For this plugin, we use a lot of YAML configuration files, which makes it easy to customize the game as needed, even without prior knowledge of the codebase.
> {style="note"}

## We made configuration files for:

[**Games**](Games.md)
: To configure properties of a game, like the world to spawn the dungeon in, the dungeon size, the levels that should spawn in the dungeon, the default equipment, and many more properties.

[**Levels**](Levels.md)
: With configurable generation parameters, like the blocks and rooms used during level generation and the enemies to spawn.

[**Entities**](Entities.md)
: With configurable properties for the entity, like entity type, max HP, damage dealt, loot table, armor and equipment,
custom entity class (for example, Mother Spiders spawn baby spiders on death)
and many other properties for entity customization.

[**Weapons**](Weapons.md)
: Category, projectile/bullet, max ammo, damage, cooldown, range, weapon item and many more properties.

[**Bullets**](Bullets.md)
: The projectile logic fired by guns: shared properties and lifecycle modules (shoot, travel, hit, expire).

[**Armors**](Armors.md)
: Item type, all the default minecraft properties like defense, speed, health. In addition, other bonus stats like damage boost, cooldown reduction, plus armor sets.

[**Loot tables**](Loot-Tables.md)
: Configurable items and their probability. Every item can either have a probability of dropping or a weight, depending on the randomization type.

[**Loot crates**](Loot-Crates.md)
: The block, the loot table used for it, the modules that run on break/open, and the sounds that are played.

[**Chemistry**](Chemistry.md)
: Elements, custom status effects and the reactions that create weapon synergies.

## Server configuration

Beyond the content files above, `config.yml` holds server-level settings:

`language`
: The default language ID (a filename in `lang/`, for example `en`).

`resource-pack-enabled` / `resource-pack-url`
: Whether to send the resource pack to joining players, and its URL.

`clear-dungeon`
: Whether generated dungeons are erased when a game ends.

`utc`
: Hour offset applied when formatting times in the statistics UI.

`default-game-structure`
: The [game structure](Games.md) used by `/sc game create` with no argument.

`lobby.world` / `lobby.x` / `lobby.y` / `lobby.z`
: Where players are teleported after leaving or finishing a game.

`database.host` / `port` / `database` / `user` / `pass`
: The MongoDB connection used for player statistics. Authentication is enabled only when both `user`
and `pass` are set.

> See [Installation &amp; Setup](Installation.md) for first-run configuration and generated files.
> {style="note"}
