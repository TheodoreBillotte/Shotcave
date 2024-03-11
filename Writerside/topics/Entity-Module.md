# Entity Module

## There are three types of modules:

[**Events**](#events)
: Events are actions that are triggered by a specific event, like when the mob is damaged, dies, or attacks.
An event can call an action or a branch.

[**Branches**](#branches)
: Branches are used to create a condition that triggers an action. For example, you can define a branch that triggers an action when the mob's health is below a certain threshold.

[**Actions**](#actions)
: Actions are the actual behavior of the mob. They can be triggered by events or branches, and they define what the mob does in response to the event or condition.

## Events
[**on-spawn**](On-Spawn-Event.md)
: This event is **triggered** when the **mob spawns** in the game.

[**on-damaged**](On-Damaged-Event.md)
: This event is **triggered** when the **mob is damaged**.

[**on-damage**](On-Damage-Event.md)
: This event is **triggered** when the mob damage another entity.

[**on-damage-player**](On-Damage-Player-Event.md)
: This event is **triggered** when the mob **damages a player**.

[**on-death**](On-Death-Event.md)
: This event is **triggered** when the **mob dies**.

[**on-retarget**](On-Retarget-Event.md)
: This event is **triggered** when the **mob retargets** to a new target.

[**on-update**](On-Update-Event.md)
: This event is **triggered** at **regular intervals** that you can **define** in the mob's configuration.

[**on-nearby-player**](On-Nearby-Player-Event.md)
: This event is **triggered** when a **player** comes within a certain **range** of the mob.

[**on-nearby-ally**](On-Nearby-Ally-Event.md)
: This event is **triggered** when an **ally** comes within a certain **range** of the mob.

[**on-nearby-enemy**](On-Nearby-Enemy-Event.md)
: This event is **triggered** when an **enemy** comes within a certain **range** of the mob.

[**angry**](Angry-Event.md)
: This meta-event is **triggered** when the mob is **angry**.
The mob is set as angry when it **takes damage**.

## Branches
[**branch**](Branch-Module.md)
: A branch is a **module** that allow you to **declare multiple times** a same **module**, because as we are using the **YAML format**, we can't declare multiple times the same module.

[**random**](Random-Module.md)
: This branch is used to execute the nester modules only if the **random** generated number is greater than a **probability**.

[**delay**](Delay-Module.md)
: This branch is used to **delay** the execution of the nested modules.

[**if**](If-Module.md)
: This branch is used to **execute** the nested modules **if** a **condition** is **true** or **false**.

[**while**](While-Module.md)
: This branch is used to **execute** the nested modules **while** a **condition** is **true**.

[**for**](For-Module.md)
: This branch is the **most complex** one because it **regroups** a set of subtypes like the **range**, **all-entities**, ...

[**time-phase**](Time-Phase-Module.md)
: This is a meta-branch that is used to execute the nested modules and events only if the game is in a specific time phase.

[**health-phase**](Health-Phase-Module.md)
: This is a meta-branch that is used to execute the nested modules and events only if the mob's health is in a specific phase.


## Actions
[**adaptive**](Adaptive-Module.md)
: This action is used to **adapt** the mob's **stats** to the number of **players** in the game.

[**block-display**](Block-Display-Module.md)
: This action is used to modify the block-display behavior if the mob is a block-display entity.

[**broadcast**](Broadcast-Module.md)
: This action is used to **broadcast** a **message** to all the **players**.

[**circular-shoot**](Circular-Shoot-Module.md)
: This action is used to make the mob **shoot** with a **weapon** in a **circular** pattern.

[**colorable**](Colorable-Module.md)
: This action is used to **change** the **color** of the mob. This action is only available for the **Colorable** entities like the **sheep**.

[**damage**](Damage-Module.md)
: This action is used to **damage** the **entity**.

[**drop**](Drop-Module.md)
: This action is used to make the mob **drop** items following a **loot-table**.

[**effect**](Effect-Module.md)
: This action is used to **apply** a **potion effect** to the mob.

[**equipment**](Equipment-Module.md)
: This action is used to **equip** the mob with **armor** and **weapons**.
It can also be used to **change** the mob's **equipment** during the game.

[**explosion**](Explosion-Module.md)
: This action is used to create an **explosion** at the mob's location.

[**following-block-display**](Following-Block-Display-Module.md)
: This action allow you to create a block-display entity that will follow the mob.

[**heal**](Heal-Module.md)
: This action is used to **heal** the mob.

[**item-display**](Item-Display-Module.md)
: This action is used to create an **item-display** entity at the mob's location.

[**kill**](Kill-Module.md)
: This action is used to **kill** the mob.

[**lifespan**](Lifespan-Module.md)
: This action is used to **set** the mob's **lifespan**. The mob will **die** after the **lifespan**.

[**metamorphosis**](Metamorphosis-Module.md)
: This action is used to **change** the mob's **type**.
It removes the current entity and replaces it with the new one only if the new entity has enough space to spawn.

[**on-ground**](On-Ground-Module.md)
: This action is used to **set** the mob **on the ground**.
You can configure an offset to set the mob at a specific height.

[**particle**](Particle-Module.md)
: This action is used to **create** **particles** at the mob's location.

[**remove**](Remove-Module.md)
: This action is used to **remove** the mob.

[**shoot**](Shoot-Module.md)
: This action is used to make the mob **shoot** with a **weapon**.

[**size**](Size-Module.md)
: This action is used to **change** the mob's **size**. This action is only available for the **resizable** entities like the **slime**.

[**sound**](Sound-Module.md)
: This action is used to **play** a **sound** at the mob's location.

[**spawn-at-player**](Spawn-At-Player-Module.md)
: This action is used to **spawn** a **mob** at the nearest **player's location**.

[**spawn**](Spawn-Module.md)
: This action is used to **spawn** a **mob** at the mob's location.

[**speed**](Speed-Module.md)
: This action is used to **change** the mob's **speed**.

[**spherical-shoot**](Spherical-Shoot-Module.md)
: This action is used to make the mob **shoot** with a **weapon** in a **spherical** pattern.

[**variable**](Variable-Module.md)
: This action is used to **set** a **variable** to a **value**.
