# Shotcave Presentation Document (en) 
Version 0.1

> A Minecraft plugin by Theobosse, Yolwoocle, Gouspourd & Alexis

<!--
TODO: allies
-->

# Overview

Shotcave is a cooperative or solo roguelike Minecraft plugin. It takes place in an abandoned mine composed of randomly generated levels. Players must defeat enemies at every level to progress. To do so, they are equipped with weapons like swords and guns. If all players die, the game ends and all progress is lost permanently.

Please note that this plugin is still in development and changes might be made. We are also open to any modifications that might be required by server owners.

## Mechanics

### Worlds

Players can explore 4 worlds that are made of 3 floors each.

**World 1** · An old abandoned coal mine

![](readme/img/world_coalmine.png)

**World 2** · A fungus-filled grotto

![](readme/img/world_mushroomcave.png)

**World 3** ·  A mysterious industrial aquifer

![](readme/img/world_aquifer.png)

**World 4** · A scorching and dangerous underground

![](readme/img/world_hell.png)

### Weapons

Here are some of the many weapons in Shotcave:

| ![](readme/img/weapon_potato_cannon.png) | ![](readme/img/weapon_ice_cannon.png) | ![](readme/img/weapon_shaman_wand.png) | ![](readme/img/weapon_keytar.png) |
| - | - | - | - |
| **Potato Cannon**  | **Freezinator**| **Shaman Wand** | **Keytar** |
| Throws a hot potato and occasionally a poisonous potato | Freezes its victim for a few seconds while dealing damage  | Summons a helpful dog ally | Shoots deadly musical notes|

Guns may have multiple properties:

- Cooldown, range, max ammo, bullets per shot, burst count…

- Status effects: fire, freeze, petrol…

Players can hold a maximum of 3 weapons. Status effects may combine to form weapon synergies: for example, hitting an enemy covered in petrol with a fire weapon will create an explosion dealing extra damage to nearby enemies. This encourages teammates to cooperate and communicate and creates interesting decisions for players.

### Enemies

Enemies will appear in levels. Some are designed to encourage a specific way of playing (for example, attacking from a distance).

#### Coal Mine

| ![](readme/img/enemy_w1_miner.png) | ![](readme/img/enemy_w1_skeleton.png) | ![](readme/img/enemy_w1_spider.png) | ![](readme/img/enemy_w1_tnt_zombie.png)
| - | - | - | - |
| **Miner Zombie**   | **Bricklayer Skeleton**| **Mother Spider**  | **TNT Zombie** |
| An old worker of the coal mine. Hasn’t been the same since the accident.   | A worker that used to be in charge of building safe tunnels for the miners.| This mother of many will release its offspring if you try to kill it.  | A pyrotechnician who has gotten out of control. Be careful of the explosions!  |

#### Fungus Grotto

| ![](readme/img/enemy_w2_mushroomguy.png) | ![](readme/img/enemy_w2_shulker.png) | ![](readme/img/enemy_w2_bee.png) | ![](readme/img/enemy_w2_slime.png)
| - | - | - | - |
| **Mushroom Zombie**| **Cave Shulker**   | **Worker Bee** | **Infected Honey Slime**   |
| A cave native that multiplies itself when it takes damage. | While it is protected in its shell, it is more vulnerable when it is in the open.  | Breaking a beehive might give you good loot, but you will have to face its residents.  | Used to be the hard work of the worker bees that were left alone for too long. |

#### Bosses

At the end of every level, players will face off against a boss. Defeating the boss is required to progress. Here are some of the bosses:

| ![](readme/img/boss_corrupted_miner.png) | ![](readme/img/boss_broodmother.png) | ![](readme/img/boss_coal_skeleton.png) |
| - | - | - |
| **Corrupted Miner**| **Broodmother**| **Blazing Coal Skeleton**  |
| A miner that has been hit harder by the accident than the others. Will run and chase players aggressively. | The mother of all spiders. Will leap at you if you’re close enough and propel its child when at a distance.| A creature that is eternally burning. Will run rapidly, shooting fireballs and leaving a trail of fire behind. |

### Items

Items might drop from enemies or loot crates.

| ![](readme/img/item_ammo.png) | ![](readme/img/item_heart.png) | ![](readme/img/item_money.png) | ![](readme/img/item_key.png) |
| - | - | - | - |
| **Ammo**   | **Health** | **Gems**   | **Keys**   |
| Recharges the player’s held weapon | Refills the player’s HP| Increases the team’s money | Unlocks locked paths   |

### Level Design

#### Layout

Levels are randomly generated in typical roguelike fashion. They follow the structure of a main path with secondary branches containing more dangerous foes and better loot.

This structure is designed to keep players working together: while the best strategy is to stay grouped on the main path, branches offer better loot and disrupt this optimal strategy. Later levels break this formula to further push players to find strategies to stay together, communicate and strategize.

![](readme/img/level_map.png)


#### Shops

Every level has a chance to have a shop. Money is shared between all players, so purchases must be made by considering the needs of your teammates.

If you hurt the shopkeeper, he will chase you aggressively. If you manage to kill him, he will drop a large amount of money.

![](readme/img/level_shop.png)


#### Locked paths

Some secondary branches require a key to be opened. These keys can unlock paths containing special treasure rooms at the end.

![](readme/img/level_door.png)

#### Floors

Levels can be composed of multiple floors with different entities on each floor and a different spawn chance for mobs.

![](readme/img/level_floors.png)


### Cooperation

#### Fainting

If a player loses all their health, they will faint. Other players will then have 30 seconds to revive them. If a player is revived, they will not lose their equipment, but they will only have 2 HP. Otherwise, they will die and will only be revived until the next level, without their previously earned equipment.

![](readme/img/todo.png)

# Technical Description

## General details

### Compatibility

Shotcave is made using the Java Spigot Library for Minecraft version 1.20.1. It might be possible to adapt it for older versions if needed.

### Resource pack

While it is recommended to play with the included resource pack, Shotcave is designed to work without a resource pack. All enemies and items are based on default Minecraft objects.

### Configuration files

For this plugin, we use a lot of YAML configuration files, which makes it easy to customize the game as needed, even without prior knowledge of the codebase.

We made config files for:

- **Games**: to configure properties of a game, like the world to spawn the dungeon in, the dungeon size, the levels that should spawn in the dungeon, the default equipment, and many more properties.

- **Levels**: with configurable generation parameters, like the blocks and rooms used during level generation and the enemies to spawn.

- **Enemies**: with configurable properties for the entity, like entity type, max HP, damage dealt, loot table, armor and equipment, custom entity class (for example, Mother Spiders spawn baby spiders on death) and many others properties for entity customization.

- **Weapons**: projectile type, max ammo, damage, cooldown, range, weapon item and previously mentioned properties.

- **Armors**: item type, all the default minecraft properties like defense, speed, health. In addition, other bonus stats like damage boost, cooldown reduction...

- **Loot tables**: configurable items and their probability. Every item can either have a probability of dropping or a weight, depending on the randomization type.

- **Loot crates**: the block, the loot table used for it, the crate type if it spawn entities and the sounds that are played on block break.

## API
### Global information
An API has been developed to allow server owners to customize the plugin as they wish. It allows developers to modify the dungeon generation, the mobs and the game itself using events.

**Note**: There is no documentation for now but it’ll be ready for the release 🙂
### Interfaces
There is an interface for every class in our game, you can use them to do things like access data of the game or call an action to play in the game when you want.
### Events
There are events for every action that can happen during the game, like when the game starts, ends, or when an entity is damaged by something or died / was killed or player events like collecting an item (like ammo, money, weapon or something else…).
Events are really useful if you want to modify an action during the game, like if a player takes damage you can play an animation or send a message to mates for help.
### Modules
#### Description
Modules are objects used to modify a specific aspect of the game, like the generation or mobs.

#### Generation Module
With these modules you can modify the dungeon generation as you wish, like the generation algorithm that places the rooms in the world, or blocks that spawn inside rooms (like loot crates, entity spawners or shop displays).


#### Entity Modules
With these modules you can fully customize the mob behavior, like the TNT Zombie who, when killed, explodes and explodes if he takes explosion damage.
Entity modules are like an event wrapper but much more easy-to-use for game designers because they can be modified from the entity's configuration. If an entity contains a module, this module is enabled for this kind of entity.

