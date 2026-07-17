# Commands

Shotcave is driven by a single root command, `/shotcave`, aliased **`/sc`**. Everything is a
subcommand of it.

```text
/sc help [page]
```

The help menu lists only the commands the sender is allowed to use.

## Permissions

Each subcommand requires its own node:

```text
command.shotcave.<subcommand>
```

For example `/sc game …` requires `command.shotcave.game`, and `/sc reload` requires
`command.shotcave.reload`.

> These nodes are **not declared with defaults**, so on a stock server they resolve to
> operator-only. Grant the specific `command.shotcave.*` nodes through your permissions plugin to give
> access to non-operators.
> {style="warning"}

## Game lifecycle

All of these share the `command.shotcave.game` permission.

| Command | Description |
|---------|-------------|
| `/sc game` or `/sc game info` | Show your current game. |
| `/sc game create [structure]` | Create a game from a [structure](Games.md) (or the default). |
| `/sc game quickstart [structure]` | Create a game and start it automatically once generated. |
| `/sc game join <host>` | Join a waiting game by its host's name. |
| `/sc game spectate <host>` | Spectate a game as a ghost. |
| `/sc game leave` | Leave the game (players can leave only while waiting). |
| `/sc game start` | Host: start the game once `min-players` is met and generation is done. |
| `/sc game next` | Advance to the next level. |
| `/sc game end [instant]` | Host: end the game (`instant` skips the 10-second delay). |
| `/sc game disband` | Host: remove a waiting game. |
| `/sc game add <player>` | Host (op): add a player. |
| `/sc game kick <player>` | Host: kick a waiting player. |
| `/sc game clear` | Remove tracked game entities. |
| `/sc game list` | List active games. |

## Player &amp; item commands

These generally require you to be inside a game.

| Command | Description |
|---------|-------------|
| `/sc weapon <id\|*\|@list> [player]` | Give a [weapon](Weapons.md), give all, or list IDs. |
| `/sc armor <id\|*\|/regex> [player]` | Give an [armor](Armors.md) piece or set. |
| `/sc ammo [amount] [@drop\|player]` | Refill the held gun, or give/drop ammo. |
| `/sc health [amount] [@drop\|player]` | Restore health, or give/drop a health pickup. |
| `/sc money <amount> [@drop\|player]` | Give or drop money. |
| `/sc key [amount] [@drop]` | Give or drop keys. |
| `/sc feed [player]` | Restore food and saturation. |
| `/sc player reset\|info\|revive\|status …` | Inspect or change your game-player state. |

## Content &amp; testing

| Command | Description |
|---------|-------------|
| `/sc mob <id\|@list> [count]` {id="mob"} | Spawn a configured [mob](Entities.md), or list IDs. |
| `/sc loottable <id>` | Roll a [loot table](Loot-Tables.md) and drop the result. |
| `/sc lootcrate block\|roomblock <id>` | Place a [loot crate](Loot-Crates.md) or a room-template marker. |
| `/sc shopdisplay spawn\|block <loot-table> [price]` | Spawn or place a shop display. |
| `/sc spawner <mob-id>` | Place a mob spawner marker. |
| `/sc purge [kill\|count]` | Remove (or count) non-player entities in your world. |

### Authoring rooms {id="room"}

Requires WorldEdit. Saves your current WorldEdit selection as a room template into
`rooms/<group>.yml`.

```text
/sc room <level> <group> <type> <room-name>
/sc room <level> <group> ALL <x-offset> <z-offset>
```

The `ALL` form captures a grid of every room type (`OPEN_SPACE`, `ONE_WALL`, `CORNER`, `TUNNEL`,
`DEAD_END`) at once.

## Administration

| Command | Permission | Description |
|---------|-----------|-------------|
| `/sc reload` | `command.shotcave.reload` | Reload most YAML configuration and managers. |
| `/sc language <id>` | `command.shotcave.language` | Change the server-wide language. |
| `/sc manual` | `command.shotcave.manual` | Open the in-game manual browser. |
| `/sc browse` | `command.shotcave.browse` | Browse and join active games via a menu. |
| `/sc stats` | `command.shotcave.stats` | Open your statistics (requires MongoDB). |
| `/sc feedback [message]` | `command.shotcave.feedback` | Submit feedback (stored in `feedback.yml`); ops can review it. |
| `/sc credits [opensource]` | `command.shotcave.credits` | Show credits / open-source licenses. |

> `/sc reload` does **not** refresh a few cached values (language, resource-pack settings, lobby, the
> default structure) or the database connection; restart the server to apply changes to those.
> {style="note"}

## Development command

A separate `/test` command exists for development. It has **no permission check** and performs many
destructive, world-changing actions. Restrict or remove access to it on production servers.
