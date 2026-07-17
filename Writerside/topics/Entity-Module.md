# Entity Module

## There are three types of modules:

[**Events**](#events)
: Events are hooks that are triggered by something happening in the game, like when the mob is damaged, dies, or attacks.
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

> Player, bullet, loot-crate and chemistry contexts expose additional events (for example `on-buy`,
> `on-pickup`, `on-hit`, `on-open`, `on-tick`). See [Weapon Modules](Weapon-Module.md),
> [Armor Modules](Armor-Module.md) and [Chemistry](Chemistry.md).
> {style="note"}

## Branches
[**branch**](Branch-Module.md)
: A branch is a **module** that allow you to **declare multiple times** a same **module**, because as we are using the **YAML format**, we can't declare multiple times the same module.

[**random**](Random-Module.md)
: This branch executes the nested modules with a given **probability** (a percentage from 0 to 100).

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

[**external-call**](External-Call-Module.md)
: This branch runs nested modules against **another** entity, selected by UUID.

## Actions

Actions are the leaf modules that perform a concrete behavior. Each has its own page; see the
[**Actions**](Actions.md) index for the full, categorized list. A quick reference:

| Category | Actions |
|----------|---------|
| General | [var](Variable-Module.md), [broadcast](Broadcast-Module.md), [drop](Drop-Module.md), [remove](Remove-Module.md), [sound](Sound-Module.md), [particle](Particle-Module.md), [explosion](Explosion-Module.md) |
| Spawning &amp; shooting | [spawn](Spawn-Module.md), [player-spawn](Spawn-At-Player-Module.md), [shoot](Shoot-Module.md), [circular-shoot](Circular-Shoot-Module.md), [spherical-shoot](Spherical-Shoot-Module.md) |
| Entity | [damage](Damage-Module.md), [heal](Heal-Module.md), [kill](Kill-Module.md), [burn](Burn-Module.md), [speed](Speed-Module.md), [size](Size-Module.md), [color](Colorable-Module.md), [on-ground](On-Ground-Module.md), [metamorphosis](Metamorphosis-Module.md), [adaptive](Adaptive-Module.md), [equipment](Equipment-Module.md), [lifespan](Lifespan-Module.md) |
| Effects | [add-potion-effect](Add-Potion-Effect-Module.md), [remove-potion-effect](Remove-Potion-Effect-Module.md), [clear-potion-effect](Clear-Potion-Effect-Module.md), [add-custom-effect](Add-Custom-Effect-Module.md), [remove-custom-effect](Remove-Custom-Effect-Module.md), [clear-custom-effect](Clear-Custom-Effect-Module.md) |
| Displays | [block-display](Block-Display-Module.md), [item-display](Item-Display-Module.md), [following-block-display](Following-Block-Display-Module.md) |
| Bullet | [hsv](HSV-Module.md), [rgb](RGB-Module.md), [ricochet](Ricochet-Module.md) |
| Loot crate | [open](Open-Module.md) |
| Behavioral | [bee](Bee-Module.md), [explosive](Explosive-Module.md), [fire-trail](Fire-Trail-Module.md), [leap](Leap-Module.md), [cloud](Cloud-Module.md), [external-call](External-Call-Module.md) |
