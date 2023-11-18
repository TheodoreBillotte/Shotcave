package fr.theobosse.shotcave;

import fr.theobosse.shotcave.api.IShotcave;
import fr.theobosse.shotcave.api.game.EndCause;
import fr.theobosse.shotcave.api.generation.generator.Generator;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.api.manager.*;
import fr.theobosse.shotcave.commands.*;
import fr.theobosse.shotcave.commands.shotcave.CommandBuilder;
import fr.theobosse.shotcave.commands.shotcave.ShotCaveCommand;
import fr.theobosse.shotcave.events.*;
import fr.theobosse.shotcave.game.GameStructure;
import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.generation.generators.Snake;
import fr.theobosse.shotcave.generation.roomblocks.LootcrateBlock;
import fr.theobosse.shotcave.generation.roomblocks.ShopDisplayBlock;
import fr.theobosse.shotcave.generation.roomblocks.SkullBlock;
import fr.theobosse.shotcave.generation.roomblocks.SpawnerBlock;
import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
import fr.theobosse.shotcave.objects.collectibles.CollectibleManager;
import fr.theobosse.shotcave.objects.entities.modules.*;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class Shotcave extends JavaPlugin implements IShotcave {

    public static Shotcave instance;

    @Override
    public void onEnable() {
        instance = this;
        PluginManager pm = getServer().getPluginManager();

        // ROOM BLOCKS
        registerRoomBlock(new ShopDisplayBlock());
        registerRoomBlock(new SpawnerBlock());
        registerRoomBlock(new LootcrateBlock());
        registerRoomBlock(new SkullBlock());

        // GENERATORS
        addGenerator("SNAKE", Snake.class);

        // CONFIGS
        Configs.register("config");
        Configs.register("weapons");
        Configs.register("armors");
        Configs.register("entities");
        Configs.register("loottables");
        Configs.register("levels");
        Configs.register("lootcrates");
        Configs.register("games");
        Configs.register("chemistry/elements");
        Configs.register("chemistry/reactions");
        Configs.register("chemistry/effects");
        Text.registerTranslations();
        Configs.load();

        // LOAD CLASSES
        Text.load();
        ChemManager.load();
        CollectibleManager.load();
        Armor.load();
        MobConfigManager.load();
        WeaponConfigManager.load();
        LootCrate.load();
        Level.load();
        GameStructure.load();

        // Setup commands
        setupShotCaveCommand();

        // COMMANDS
        Objects.requireNonNull(getCommand("shotcave")).setExecutor(new ShotCaveCommand());
        Objects.requireNonNull(getCommand("test")).setExecutor(new TestCommand());

        // EVENTS
        pm.registerEvents(new BlockGameEvent(), this);
        pm.registerEvents(new GamePlayerEvent(), this);
        pm.registerEvents(new GhostEvent(), this);
        pm.registerEvents(new LootCrateEvent(), this);
        pm.registerEvents(new EnemiesEvent(), this);
        pm.registerEvents(new WeaponEvent(), this);
        pm.registerEvents(new ProjectileLandingEvent(), this);
        pm.registerEvents(new TeleportEvent(), this);
        pm.registerEvents(new RetargetEvent(), this);
        pm.registerEvents(new ItemEvent(), this);
        pm.registerEvents(new GameEntityModuleEvents(), this);

        UIManager.load();

        // ENTITY MODULES
        loadGameEntityModules();
    }

    @Override
    public void onDisable() {
        GameManager.getGames().values().stream().toList()
                .forEach(game ->
                        game.end(true, EndCause.SERVER_SHUTDOWN)
                );
    }

    private void setupShotCaveCommand() {
        registerNewCommand("help", new HelpCommand());
        registerNewCommand("weapon", new WeaponCommand());
        registerNewCommand("armor", new ArmorCommand());
        registerNewCommand("ammo", new AmmoCommand());
        registerNewCommand("mob", new MobCommand());
        registerNewCommand("lootcrate", new LootCrateCommand());
        registerNewCommand("health", new HealthCommand());
        registerNewCommand("money", new MoneyCommand());
        registerNewCommand("feed", new FeedCommand());
        registerNewCommand("spawner", new SpawnerCommand(), new MobCommand());
        registerNewCommand("room", new RoomCommand());
        registerNewCommand("purge", new PurgeCommand());
        registerNewCommand("game", new GameCommand());
        registerNewCommand("player", new PlayerCommand());
        registerNewCommand("reload", new ReloadCommand());
        registerNewCommand("language", new LanguageCommand());
        registerNewCommand("shopdisplay", new ShopDisplayCommand());
        registerNewCommand("key", new KeyCommand());
        registerNewCommand("loottable", new LootTableCommand());
        registerNewCommand("chem", new ChemCommand());
        registerNewCommand("credits", new CreditsCommand());
    }

    private void loadGameEntityModules() {
        // PHASES
        GameEntityModuleManager.addModule("time-phases", TimePhaseEntityModule.class);
        GameEntityModuleManager.addModule("health-phases", HealthPhaseEntityModule.class);

        // UTILS
        GameEntityModuleManager.addModule("climbless", ClimblessEntityModule.class);
        GameEntityModuleManager.addModule("size", SizeEntityModule.class);
        GameEntityModuleManager.addModule("color", ColorableEntityModule.class);
        GameEntityModuleManager.addModule("bee", BeeEntityModule.class);
        GameEntityModuleManager.addModule("display", DisplayEntityModule.class);

        // SKILLS
        GameEntityModuleManager.addModule("death-spawn", DeathSpawnEntityModule.class);
        GameEntityModuleManager.addModule("explosive", ExplosiveEntityModule.class);
        GameEntityModuleManager.addModule("shopkeeper", ShopKeeperEntityModule.class);
        GameEntityModuleManager.addModule("metamorphosis", MetamorphosisEntityModule.class);
        GameEntityModuleManager.addModule("spawn-when-nearby", SpawnWhenNearbyEntityModule.class);
        GameEntityModuleManager.addModule("damaged-spawn", DamagedSpawnEntityModule.class);
        GameEntityModuleManager.addModule("fire-trail", FireTrailEntityModule.class);
        GameEntityModuleManager.addModule("leap", LeapEntityModule.class);
        GameEntityModuleManager.addModule("shoot", ShootEntityModule.class);
        GameEntityModuleManager.addModule("circular-shoot", CircularShootEntityModule.class);
        GameEntityModuleManager.addModule("spherical-shoot", SphericalShootEntityModule.class);
        GameEntityModuleManager.addModule("spawn", SpawnEntityModule.class);
        GameEntityModuleManager.addModule("player-spawn", SpawnAtPlayerEntityModule.class);
        GameEntityModuleManager.addModule("dynamite", DynamiteEntityModule.class);
        GameEntityModuleManager.addModule("cloud", CloudEntityModule.class);
        GameEntityModuleManager.addModule("particle", ParticleEntityModule.class);
        GameEntityModuleManager.addModule("effect", EffectEntityModule.class);
        GameEntityModuleManager.addModule("lifespan", LifespanEntityModule.class);
        GameEntityModuleManager.addModule("test", TestEntityModule.class);

        // LOAD
        GameEntityModuleManager.load();
    }

    public void registerNewCommand(String name, CommandExecutor executor) {
        CommandBuilder builder = new CommandBuilder(name)
                .setUsage("command." + name + ".usage")
                .setDescription("command." + name + ".description")
                .setPermission("command.shotcave." + name)
                .setCommandExecutor(executor);

        if (executor instanceof TabCompleter)
            builder.setTabCompleter((TabCompleter) executor);

        ShotCaveCommand.registerCommand(builder);
    }

    public void registerNewCommand(String name, CommandExecutor executor, TabCompleter tabCompleter) {
        CommandBuilder builder = new CommandBuilder(name)
                .setUsage("command." + name + ".usage")
                .setDescription("command." + name + ".description")
                .setPermission("command.shotcave." + name)
                .setCommandExecutor(executor)
                .setTabCompleter(tabCompleter);

        ShotCaveCommand.registerCommand(builder);
    }

    public void addGenerator(String name, Class<? extends Generator> generator) {
        GeneratorManager.addGenerator(name, generator);
    }

    public void registerRoomBlock(IRoomBlock roomBlock) {
        RoomBlockManager.register(roomBlock);
    }
}
