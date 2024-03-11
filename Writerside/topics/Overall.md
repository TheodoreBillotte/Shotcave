# Shotcave Presentation

> A Minecraft plugin by Theobosse, Yolwoocle, Gouspourd & Alexis

<!--
TODO: allies
-->

# Game Overview

Shotcave is a cooperative or solo roguelike Minecraft plugin. It takes place in an abandoned mine composed of randomly generated levels. Players must defeat enemies at every level to progress. To do so, they are equipped with weapons like swords and guns. If all players die, the game ends and all progress is lost permanently.

Please note that this plugin is still in development and changes might be made. We are also open to any modifications that might be required by server owners.

## Mechanics

### Worlds

Players can explore 4 worlds that are made of 3 floors each.

<tabs group="worlds">
<tab title="Coal Mine" group-key="coal-mine">
An old abandoned coal mine

![](world_coalmine.png)
</tab>
<tab title="Fungus Grotto" group-key="fungus-grotto">
A fungus-filled grotto

![](world_mushroomcave.png)
</tab>
<tab title="Glittering Aquifer" group-key="glittering-aquifer">
A mysterious industrial aquifer

![](world_aquifer.png)
</tab>
<tab title="Scorching Depths" group-key="scorching-depths">
A scorching and dangerous underground

![](world_hell.png)
</tab>
</tabs>

### Weapons

#### Here are some of the many weapons in Shotcave:

<tabs group="worlds">
<tab title="Coal Mine" group-key="coal-mine">
<table width="50%">
<tr><td><img src="weapon_potato_cannon.png" alt="" width="128" /></td><td><img src="weapon_ice_cannon.png" alt="" width="128" /></td><td><img src="weapon_shaman_wand.png" alt="" width="228" /></td><td><img src="weapon_keytar.png" alt="" width="256" /></td></tr>
<tr><td><control>Potato Cannon</control></td><td><control>Freezinator</control></td><td><control>Shaman Wand</control></td><td><control>Keytar</control></td></tr>
<tr><td>Throws a hot potato and occasionally a poisonous potato</td><td>Freezes its victim for a few seconds while dealing damage</td><td>Summons a helpful dog ally</td><td>Shoots deadly musical notes</td></tr>
</table>
</tab>
<tab title="Fungus Grotto" group-key="fungus-grotto">
</tab>
<tab title="Glittering Aquifer" group-key="glittering-aquifer">
</tab>
<tab title="Scorching Depths" group-key="scorching-depths">
</tab>
</tabs>

**Guns** may have multiple properties:
: - Cooldown, range, max ammo, bullets per shot, burst count…
: - Status effects: fire, freeze, petrol…

> Players can hold a maximum of **3 weapons**. 
> Status effects may combine to form weapon **synergies**:
> 
> for example, hitting an enemy covered in **petrol** with a **fire** weapon will create an **explosion** dealing extra damage to nearby enemies. 
> 
> This encourages teammates to **cooperate** and **communicate** and creates interesting **decisions** for players.

### Enemies

Enemies will appear in levels. Some are designed to encourage a specific way of playing (for example, attacking from a distance).

<tabs group="worlds">
<tab title="Coal Mine" group-key="coal-mine">
<table>
<tr><td><img src="enemy_w1_miner.png" alt="" /></td><td><img src="enemy_w1_skeleton.png" alt="" /></td><td><img src="enemy_w1_spider.png" alt="" /></td><td><img src="enemy_w1_tnt_zombie.png" alt="" /></td></tr>
<tr><td><control>Miner Zombie</control></td><td><control>Bricklayer Skeleton</control></td><td><control>Mother Spider</control></td><td><control>TNT Zombie</control></td></tr>
<tr><td>An old worker of the coal mine. It Hasn't been the same since the accident.</td><td>A worker that used to be in charge of building safe tunnels for the miners.</td><td>This mother of many will release its offspring if you try to kill it.</td><td>A pyrotechnician who has gotten out of control. Be careful of the explosions!</td></tr>
</table>
</tab>
<tab title="Fungus Grotto" group-key="fungus-grotto">
<table>
<tr><td><img src="enemy_w2_mushroomguy.png" alt="" /></td><td><img src="enemy_w2_shulker.png" alt="" /></td><td><img src="enemy_w2_bee.png" alt="" /></td><td><img src="enemy_w2_slime.png" alt="" /></td></tr>
<tr><td><control>Mushroom Zombie</control></td><td><control>Cave Shulker</control></td><td><control>Worker Bee</control></td><td><control>Infected Honey Slime</control></td></tr>
<tr><td>A cave native that multiplies itself when it takes damage.</td><td>While it is protected in its shell, it is more vulnerable when it is in the open.</td><td>Breaking a beehive might give you good loot, but you will have to face its residents.</td><td>It Used to be the hard work of the worker bees that were left alone for too long.</td></tr>
</table>
</tab>
<tab title="Glittering Aquifer" group-key="glittering-aquifer">
</tab>
<tab title="Scorching Depths" group-key="scorching-depths">
</tab>
<tab title="Bosses">
At the end of every level, players will face off against a boss. Defeating the boss is required to progress. Here are some of the bosses:

<table>
<tr><td><img src="boss_corrupted_miner.png" alt="" /></td><td><img src="boss_broodmother.png" alt="" /></td><td><img src="boss_coal_skeleton.png" alt="" /></td></tr>
<tr><td><control>Corrupted Miner</control></td><td><control>Broodmother</control></td><td><control>Blazing Coal Skeleton</control></td></tr>
<tr><td>A miner that has been hit harder by the accident than the others. Will run and chase players aggressively.</td><td>The mother of all spiders. It Will leap at you if you’re close enough and propel its child when at a distance.</td><td>A creature that is eternally burning. Will run rapidly, shooting fireballs and leaving a trail of fire behind.</td></tr>
</table>
</tab>
</tabs>

### Items

Items might drop from **enemies** or **loot crates**.

| ![](item_ammo.png) | ![](item_heart.png) | ![](item_money.png) | ![](item_key.png) |
| - | - | - | - |
| **Ammo**   | **Health** | **Gems**   | **Keys**   |
| Recharges the player’s held weapon | Refills the player’s HP| Increases the team’s money | Unlocks locked paths   |

### Level Design

<tabs>
<tab title="Layout">
Levels are randomly generated in typical roguelike fashion. They follow the structure of a main path with secondary branches containing more dangerous foes and better loot.

This structure is designed to keep players working together: while the best strategy is to stay grouped on the main path, branches offer better loot and disrupt this optimal strategy. Later levels break this formula to further push players to find strategies to stay together, communicate and strategize.

![](level_map.png)
</tab>
<tab title="Shops">
Every level has a chance to have a shop. Money is shared between all players, so purchases must be made by considering the needs of your teammates.

If you hurt the shopkeeper, he will chase you aggressively. If you manage to kill him, he will drop a large amount of money.

![](level_shop.png)
</tab>
<tab title="Locked paths">
Some secondary branches require a key to be opened. These keys can unlock paths containing special treasure rooms at the end.

![](level_door.png)
</tab>
<tab title="Floors">
Levels can be composed of multiple floors with different entities and different spawn chances on each floor.

![](level_floors.png)
</tab>
</tabs>

### Cooperation

#### Fainting

If a player loses all their health, they will faint. Other players will then have 30 seconds to revive them. If a player is revived, they will not lose their equipment, but they will only have 2 HP. Otherwise, they will die and will only be revived until the next level, without their previously earned equipment.

![](todo.png)

## Technical Description

### General details

Compatibility
: Shotcave is made using the Java Spigot Library for Minecraft version 1.20.1. It might be possible to adapt it for other versions if needed.

Resource pack
: While it is recommended to play with the included resource pack, Shotcave is designed to work without a resource pack. All enemies and items are based on default Minecraft objects.

<deflist>
    <def title="Commands">
        The plugin uses a few commands to manage the game. They are designed to be easy to use and understand.
        <note>
            We also have a help menu that displays only the commands that the player can use at the moment.<br></br>
            Just type <code>/shotcave help</code> to display the help menu.
        </note>
    </def>
</deflist>

[Configuration](Configurations.md)
: The plugin uses a lot of YAML configuration files, which makes it easy to customize the game as needed, even without prior knowledge of the codebase.

[API](API.md)
: An API has been developed to allow server owners to customize the plugin as they wish. It allows developers to modify the dungeon generation, the mobs and the game itself using events.
