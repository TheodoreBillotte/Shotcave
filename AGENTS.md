# Shotcave Repository Notes

## Build And Verification

- Use system Maven; this repository has no Maven wrapper. The current `pom.xml` requires JDK 25 and targets Spigot `26.2-R0.1-SNAPSHOT`.
- Run `mvn compile` for a focused Java check. Run `mvn clean package` for the full shade pipeline.
- Deploy `target/Shotcave-1.0-SNAPSHOT.jar`. `original-Shotcave-1.0-SNAPSHOT.jar` is an intermediate artifact.
- There is no JUnit test tree, CI workflow, linter, or formatter configuration. `src/main/java/fr/ninesliced/shotcave/tests/TestAmountRange.java` is a manual helper and is not run by `mvn test`.
- Validate Writerside XML with `xmllint --noout Writerside/writerside.cfg Writerside/sd.tree`; no repository-local Writerside build or link checker is configured.
- Direct `net.minecraft.*` use makes server-version changes non-trivial. Spigot 26.2 uses the unobfuscated server artifact and no longer needs the old SpecialSource remap executions; review `src/main/java/fr/ninesliced/shotcave/tool/{EntityUtil,VersionMapper,SkullCreator}.java` when changing `spigot.version`.

## Architecture

- `src/main/java/fr/ninesliced/shotcave/Shotcave.java` is the plugin entrypoint and composition root. Its startup order matters: register room blocks/generators and configs, load YAML, initialize MongoDB, load managers, levels and game structures, register commands/listeners/UI, then register and parse modules.
- `api/` contains the public interfaces and Bukkit events. Runtime implementations live under `game/`, `generation/`, and `object/`; singleton registries/loaders live under `manager/`; Bukkit-to-domain dispatch lives under `listener/`.
- `src/main/resources/*.yml`, `chemistry/`, `lang/`, and `rooms/` are runtime defaults copied into `plugins/Shotcave/`. Schema changes usually require updating the loader/manager, shipped YAML, and Writerside reference together.
- `src/main/resources/Shotcave-Configs.zip` is not loaded by the plugin; edit the individual YAML resources instead.

## Runtime Gotchas

- A server smoke test needs a disposable Spigot 26.2 world: shipped games expect a loaded `flat` world, the return lobby defaults to `world`, and gameplay changes blocks, inventories, and world gamerules. `run/` is ignored and is the intended local sandbox location.
- MongoDB is initialized unconditionally during `onEnable()` from `config.yml`; there is no database-disable switch. Stats access and writes are synchronous.
- WorldEdit, PlaceholderAPI, and MythicMobs are `provided` dependencies and are not shaded. Although `plugin.yml` lists them as soft dependencies, test the plugin without each dependency before assuming an edited code path remains optional.
- `plugin.yml` declares `api-version: 26.2`, matching the Maven target. Maven resource filtering is disabled, so `${project.version}` remains literal in the built `plugin.yml`.
- `PluginConfig` is a cached singleton. `/sc reload` reloads YAML and managers but does not rebuild `PluginConfig` or the Mongo client; use a full restart when testing main-config or database changes.
- `Text.registerTranslationFile()` overwrites registered `lang/*.yml` files on startup. Make translation changes in `src/main/resources/lang/`, not only in a generated server data folder.

## Modules And Scripting

- Built-in YAML keys are registered centrally in `Shotcave.loadGameEntityModules()`. Parsing is reflection-based through `ModuleManager` and `ConfigUtils.getGameActions()`.
- A new module class needs a public constructor accepting exactly `ConfigurationContext`, an `onLoad()` implementation, registry entry, appropriate listener/update dispatch, a Writerside topic, and a `Writerside/sd.tree` entry.
- Module keys are global rather than scoped by container. `on-shoot` is currently registered twice; `OnShootBulletModule` overwrites `OnShootPlayerModule`.
- Modules are loaded into mobs, armor pieces, armor sets and steps, weapons, bullets, loot crates, chemistry effects, and reactions. Unknown keys are silently skipped.
- `ModuleManager.load()` appends parsed modules without clearing existing container module lists. Repeated `/sc reload` calls can duplicate module execution; do not use reload behavior as proof that a module runs once.
- YAML supports mapping form for unique keys and list form for repeated keys. Preserve both paths in `ConfigUtils.getGameActions()` when changing parsing.

## Commands And API

- Only `/shotcave` (`/sc`) and `/test` are declared in `plugin.yml`. Add normal subcommands in `Shotcave.setupShotCaveCommand()`; their permission is generated as `command.shotcave.<name>`.
- Keep extension-facing types in `api/`. Third-party plugins obtain the API by casting the Bukkit `Shotcave` plugin to `IShotcave`; there is no Bukkit service registration.

## Documentation

- `Writerside/` is the technical documentation source; `README*` is an older presentation and may conflict with executable configuration.
- Every Writerside topic must be added to `Writerside/sd.tree` or it will not appear. Keep each module's per-class page synchronized with its Java key, parameters, defaults, context, and registration status.
