# Installation &amp; Setup

This page covers installing Shotcave on a server, the files it generates, and starting your first game.

## Requirements

| Requirement | Notes |
|-------------|-------|
| Server | Spigot/Paper **26.2** (the plugin is built against Spigot 26.2). |
| Java | **Java 25**. |
| MongoDB | Required for player statistics. Configure it in [`config.yml`](Configurations.md). |
| PlaceholderAPI | Practically required — the variable system references it during startup. |

Optional soft dependencies, loaded if present:

- **WorldEdit** — needed only to author room templates with [`/sc room`](Commands.md#room).
- **MythicMobs** — lets `entity-type` reference Mythic mob IDs.
- **Multiverse-Core** — only affects load order so a custom dungeon world is loaded first.

> Shotcave changes world **gamerules** globally and several listeners affect all entities on the
> server. Run it on a **dedicated server or world**, not a shared survival world.
> {style="warning"}

## Install

1. Place `Shotcave.jar` in the server's `plugins/` folder.
2. Make sure a world named `flat` is loaded (all bundled structures generate into it). If `flat` is
   missing, Shotcave falls back to the first loaded world and logs a warning.
3. Start the server once to generate the configuration.
4. Stop the server, edit the configuration (at minimum the [database](Configurations.md) and
   [lobby](Configurations.md) settings), then start again.

## Generated files

On first start, Shotcave creates `plugins/Shotcave/` with:

```text
config.yml
games.yml          levels.yml         entities.yml
weapons.yml        bullets.yml        armors.yml
armor-sets.yml     loottables.yml     lootcrates.yml
collectibles.yml   manual.yml         feedback.yml
lang/en.yml        (fr.yml on demand)
chemistry/elements.yml  chemistry/effects.yml  chemistry/reactions.yml
rooms/*.yml        (room templates for each level group)
```

> Existing config files are **kept** and never migrated. Language files under `lang/` are the
> exception: they are **overwritten on every startup**, so edit translations elsewhere or expect them
> to reset.
> {style="note"}

## Starting a game

1. Configure the return lobby in [`config.yml`](Configurations.md) (`lobby.world`, `x`, `y`, `z`).
2. Create a game from the default structure:

   ```text
   /sc game create
   ```

   Or pick a structure defined in [`games.yml`](Games.md):

   ```text
   /sc game create normal
   ```

3. Wait for generation to finish, then start it:

   ```text
   /sc game start
   ```

   To create and auto-start in one step, use `/sc game quickstart`.

4. Other players join with `/sc game join <host>` (or through `/sc browse`).

See the [Commands](Commands.md) reference for the full lifecycle and admin commands.

## Resource pack

Shotcave sends its resource pack to every joining player by default. It is designed to be **playable
without** the pack — all entities and items use vanilla models. You can disable or change the pack in
[`config.yml`](Configurations.md) (`resource-pack-enabled`, `resource-pack-url`).
