# API

Shotcave exposes a developer API so other plugins can extend it: add custom [modules](Modules.md) and
[actions](Actions.md), register new dungeon generators and room blocks, add subcommands, and react to
in-game [events](#events).

> The API is still evolving alongside the plugin. Interfaces live in the
> `fr.ninesliced.shotcave.api` package; prefer those over implementation classes.
> {style="warning"}

## Adding Shotcave as a dependency

Declare a hard dependency so Shotcave loads first:

```yaml
# your plugin.yml
depend:
  - Shotcave
```

## Getting the API

The plugin's main class implements `IShotcave`. Obtain it from the plugin manager and cast:

```java
Plugin plugin = Bukkit.getPluginManager().getPlugin("Shotcave");
if (!(plugin instanceof IShotcave shotcave)) {
    throw new IllegalStateException("Shotcave API unavailable");
}
```

`IShotcave` is the entry point to every manager:

| Method | Purpose |
|--------|---------|
| `registerNewCommand(name, executor)` | Register a `/shotcave` subcommand. |
| `addGenerator(name, generatorClass)` | Register a dungeon generation algorithm. |
| `registerRoomBlock(roomBlock)` | Register a custom serialized room block. |
| `getGameManager()` | Games, players and objects. |
| `getEntityManager()` | Convert Bukkit entities to Shotcave entities. |
| `getMobConfigManager()` | Mob definitions. |
| `getWeaponConfigManager()` | Weapon definitions and instances. |
| `getChemistryManager()` | Effects and reactions. |
| `getGameEntityModuleManager()` | The module registry. |
| `getGeneratorManager()` | Generator registry. |
| `getRoomBlockManager()` | Room-block registry. |

## Timing: register during `onLoad`

Shotcave parses **all** configuration once, late in its own `onEnable`. Register custom modules,
generators and room blocks in your plugin's `onLoad()` so they exist before that parse. Registering
during a normal `onEnable` is usually too late.

## Custom modules {id="custom-modules"}

A custom action is a class that:

- extends `GameAction`,
- has a **public constructor taking exactly one `ConfigurationContext`**,
- implements `onLoad()` to read its config,
- optionally overrides `action(...)`,
- optionally implements `IUpdateModule` for per-tick behavior.

```java
public final class MessageAction extends GameAction {
    private StringResult message;

    public MessageAction(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        message = getSection().getString("message", "Hello");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variables, IModularObject object) {
        event.getGame().broadcast(message.get(variables));
    }
}
```

Register it early:

```java
@Override
public void onLoad() {
    Plugin plugin = Bukkit.getPluginManager().getPlugin("Shotcave");
    if (plugin instanceof IShotcave api) {
        api.getGameEntityModuleManager().addModule("my-message", MessageAction.class);
    }
}
```

Then use the key in any `modules` block:

```yaml
modules:
  on-spawn:
    my-message:
      message: "Hello {entity_name}"
```

> Custom keys that collide with a built-in module name are overwritten by the built-in, which is
> registered late in Shotcave's startup. Pick a unique, namespaced key.
> {style="warning"}

## Custom generators

A generator extends `Generator`, takes an `IDungeonGenerator` in its constructor, and implements
`generateMaze(...)`:

```java
public final class MyGenerator extends Generator {
    public MyGenerator(IDungeonGenerator generator) {
        super(generator);
    }

    @Override
    public MazeInfo generateMaze(GenerationRoomType[][] maze, Vector3i start) {
        // ... build the maze ...
    }
}
```

Register it, then reference it from a [level's](Levels.md) `generation.generator-type`:

```java
api.addGenerator("MY_GENERATOR", MyGenerator.class);
```

## Events

Shotcave fires standard Bukkit events for the whole game lifecycle. Listen to them like any Bukkit
event. They are grouped by subject:

<deflist>
<def title="Game">
Lifecycle events such as game end (<code>GameEndEvent</code>), level changes, and generation.
</def>
<def title="Player">
<code>GamePlayerBuyEvent</code>, <code>GamePlayerDropEvent</code>,
<code>GamePlayerPickUpCollectibleEvent</code>, <code>GamePlayerFaintEvent</code>,
<code>GamePlayerReviveEvent</code>, <code>GamePlayerKillGameLivingEntityEvent</code>,
<code>GamePlayerOpenDoorEvent</code>, <code>GamePlayerOpenLootCrateEvent</code>, and more.
</def>
<def title="Entity">
<code>GameEntitySpawnEvent</code>, <code>GameLivingEntityDamagedEvent</code>,
<code>GameLivingEntityDamageGameLivingEntityEvent</code>,
<code>GameLivingEntityDeathEvent</code>, <code>GameLivingEntityChangeTargetEvent</code>.
</def>
<def title="Bullet">
<code>GameBulletShootEvent</code>, <code>GameBulletTravelEvent</code>,
<code>GameBulletHitEvent</code>, <code>GameBulletExpireEvent</code>.
</def>
<def title="Loot crate">
<code>GameLootCrateOpenEvent</code>, <code>GameLootCrateDamagedEvent</code>.
</def>
<def title="Chemistry">
<code>GameEffectApplyEvent</code>, <code>GameEffectUpdateEvent</code>,
<code>GameEffectRemoveEvent</code>, <code>GameReactionTriggerEvent</code>.
</def>
</deflist>

Many of these are `Cancellable`, which lets you veto damage, purchases, pickups and crate openings.

> Some declared events are not emitted by the current build, and a few cancellable events ignore
> cancellation on certain code paths. When in doubt, test the specific event you rely on.
> {style="note"}

## Modules and generation

### Generation
Custom generators control how rooms are laid out in the world. Room blocks let you register special
blocks that are recognised inside room templates (loot crates, spawners, shop displays).

### Entity modules
Entity [modules](Entity-Module.md) are an easy-to-use wrapper over the entity events above. If an
entity's configuration contains a module, that behavior is enabled for every entity of that kind — no
Java required.
