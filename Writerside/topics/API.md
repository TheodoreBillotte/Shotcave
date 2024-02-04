# API
## Global information
An API has been developed to allow server owners to customize the plugin as they wish. It allows developers to modify the dungeon generation, the mobs and the game itself using events.

> **Note**: There is no documentation for now but it’ll be ready for the release 🙂
{style="warning"}

## Interfaces
There is an interface for every class in our game, you can use them to do things like access data of the game or call an action to play in the game when you want.

## Events
There are events for every action that can happen during the game, like when the game starts, ends, or when an entity is damaged by something or died / was killed or player events like collecting an item (like ammo, money, weapon or something else…).
Events are really useful if you want to modify an action during the game, like if a player takes damage you can play an animation or send a message to mates for help.
## Modules

### Description
Modules are objects used to modify a specific aspect of the game, like the generation or mobs.

### Generation Module
With these modules you can modify the dungeon generation as you wish, like the generation algorithm that places the rooms in the world, or blocks that spawn inside rooms (like loot crates, entity spawners or shop displays).

### Entity Modules
With these modules you can fully customize the mob behavior with a complete scripting system in a YAML file that works like a programming language, but simplified, with only needed actions.

Entity modules are like an event wrapper but much more easy-to-use for game designers because they can be modified from the entity's configuration. If an entity contains a module, this module is enabled for this kind of entity.
