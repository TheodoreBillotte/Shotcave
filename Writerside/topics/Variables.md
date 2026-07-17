# Variables

## Description
Variables are used to store data in the game, like mob information, player data, and game settings.
You can use variables to customize the game's behavior and create complex interactions between entities.

## Variables Format
Variables are defined with the following format:
```yaml
variable_name: value
```
And you can use them in modules like this:
```yaml
mob:
   on-spawn:
      action1: "{variable_name}"
      action2: "{variable_name} * 5"
```

## Types of Variables
There are four types of variables:
- [Global Variables](#global-variables)
- [Mob Variables](#mob-variables)
- [Event Variables](#event-variables)
- [Local Variables](#local-variables)

### Global Variables
Global variables are used to store data that is accessible from anywhere in the game.
They contain game information, like the game's name and player count.

#### Variables List (Game)
| Variable Name                  | Type    | Description                                                       |
|--------------------------------|---------|-------------------------------------------------------------------|
| **game**                       | String  | The game's **name**.                                              |
| **game_host**                  | String  | The game's **host**.                                              |
| **game_max_players**           | Integer | The **maximum** number of **players** allowed in the game.        |
| **game_min_players**           | Integer | The **minimum** number of **players** required to start the game. |
| **game_players**               | Integer | The **number** of **players** in the game.                        |
| **game_levels**                | Integer | The **number** of **levels** in the game.                         |
| **game_level**                 | Integer | The **current level** of the game.                                |
| **game_level_name**            | String  | The **name** of the **current level**.                            |
| **game_state**                 | String  | The **current state** of the game.                                |
| **game_money**                 | Integer | The amount of **money** in the game.                              |
| **game_remaining_mobs**        | Integer | The **number** of **mobs remaining** in the game.                 |
| **game_level_spawned_mobs**    | Integer | The **number** of **mobs spawned** in the current level.          |
| **game_bosses**                | Integer | The **number** of **bosses** in the game.                         |
| **game_bosses_health**         | Integer | The **health** of the **bosses** in the game.                     |
| **game_bosses_max_health**     | Integer | The **maximum health** of the **bosses** in the game.             |
| **game_bosses_health_percent** | Integer | The **health percentage** of the **bosses** in the game.          |
| **game_duration_ms**           | Integer | The **duration** of the game in **milliseconds**.                 |
| **game_duration_s**            | Integer | The **duration** of the game in **seconds**.                      |

### Mob Variables
Mob variables are used to store data that is specific to a mob.
They contain information about the mob's health, damage, and behavior.

#### Variables List (Entity)
| Variable Name        | Type    | Description                                                                                     |
|----------------------|---------|-------------------------------------------------------------------------------------------------|
| **entity_type**      | String  | The **Minecraft entity type** for the mob.                                                      |
| **entity_name**      | String  | The **display name** of the mob.                                                                |
| **entity_uuid**      | String  | The **unique identifier** for the mob.                                                          |
| **entity_id**        | Integer | The **ID** of the mob relative to the [`entities.yml`](Entities.md) file.                       |
| **entity_game**      | String  | The **game** in which the mob is spawned.                                                       |
| **entity_boss**      | Boolean | Indicates whether the mob is a **boss** or not.                                                 |
| **entity_important** | Boolean | Indicates whether the mob is **important** or not. If the mob is counted in the remaining mobs. |
| **entity_alive**     | Boolean | Indicates whether the mob is **alive** or not.                                                  |

> The below variables are only available if the mob is a living entity.
{style="warning"}

| Variable Name          | Type    | Description                                                         |
|------------------------|---------|---------------------------------------------------------------------|
| **entity_health**      | Integer | The **health points** of the mob.                                   |
| **entity_max_health**  | Integer | The **maximum health points** of the mob.                           |
| **entity_damage**      | Integer | The **damage** dealt by the mob.                                    |
| **entity_speed**       | Double  | The **movement speed** of the mob.                                  |
| **entity_knockback**   | Double  | The **knockback resistance** of the mob.                            |
| **entity_range**       | Double  | The **target range** of the mob.                                    |
| **entity_show_health** | Boolean | Indicates whether the mob's **health bar** is shown or not.         |
| **entity_elements**    | List    | The **elements** of the mob. The values are comma-separated strings. |

### Prefixed variables
Many events expose another entity under a **prefix**, such as `victim_`, `damager_`, `target_`,
`ally_`, `enemy_`, `player_`, `killer_`, `shooter_` or `source_`. Each prefix provides the same base
fields as the entity list above (`<prefix>_type`, `<prefix>_uuid`, `<prefix>_name`, `<prefix>_boss`,
`<prefix>_important`, `<prefix>_alive`).

> Living-entity stats such as `_health`, `_max_health` and `_damage` exist **only** under the mob's own
> `entity_` prefix. `victim_health` or `target_health`, for example, are not available.
> {style="warning"}

### Event Variables
Event variables are used to store data that is specific to an event.
They are only available inside an event context.

#### Usage (Event)
You can refer to the [**Entity Module**](Entity-Module.md#events) for more information about events and how to use them.
There is specific information about the variables used in each event.

### Local Variables
Local variables are used to store data inside an entity.
It can be done using modules and actions.

#### Usage (Module)
You can refer to the [**Entity Module**](Entity-Module.md#actions) for more information about modules and how to use them.
There is the module **Variable** that allows you to create and update local variables.
