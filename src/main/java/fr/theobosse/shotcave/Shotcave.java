package fr.theobosse.shotcave;

import fr.theobosse.shotcave.api.IShotcave;
import fr.theobosse.shotcave.api.game.EndCause;
import fr.theobosse.shotcave.api.generation.generator.IGenerator;
import fr.theobosse.shotcave.api.generation.rooms.IRoomBlock;
import fr.theobosse.shotcave.api.manager.GameEntityModuleManager;
import fr.theobosse.shotcave.commands.*;
import fr.theobosse.shotcave.commands.shotcave.CommandBuilder;
import fr.theobosse.shotcave.commands.shotcave.ShotCaveCommand;
import fr.theobosse.shotcave.events.*;
import fr.theobosse.shotcave.game.GameStructure;
import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.api.manager.GeneratorManager;
import fr.theobosse.shotcave.generation.generators.Snake;
import fr.theobosse.shotcave.generation.generators.Traveler;
import fr.theobosse.shotcave.generation.roomblocks.*;
import fr.theobosse.shotcave.api.manager.GameManager;
import fr.theobosse.shotcave.api.manager.RoomBlockManager;
import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.entities.modules.TestEntityModule;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.objects.weapons.Weapon;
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
        addGenerator("TRAVELER", Traveler.class);
        addGenerator("SNAKE", Snake.class);

        // ENTITY MODULES
        GameEntityModuleManager.addModule("test", TestEntityModule.class);

        // CONFIGS
        Configs.register("config");
        Configs.register("weapons");
        Configs.register("armors");
        Configs.register("mobs");
        Configs.register("loots");
        Configs.register("levels");
        Configs.register("loot-crates");
        Configs.register("games");
        Text.registerTranslations();
        Configs.load();

        // LOAD CLASSES
        Text.load();
        Collectible.load();
        Armor.load();
        MobConfig.load();
        Weapon.load();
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

        UIManager.load();
    }

    @Override
    public void onDisable() {
        GameManager.getGames().forEach((name, game) -> game.end(true, EndCause.SERVER_SHUTDOWN));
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
        registerNewCommand("reload", new RLReloadCommand());
        registerNewCommand("language", new LanguageCommand());
        registerNewCommand("shopdisplay", new ShopDisplayCommand());
        registerNewCommand("key", new KeyCommand());
        registerNewCommand("loottable", new LootTableCommand());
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

    public void addGenerator(String name, Class<? extends IGenerator> generator) {
        GeneratorManager.addGenerator(name, generator);
    }

    public void registerRoomBlock(IRoomBlock roomBlock) {
        RoomBlockManager.register(roomBlock);
    }
}
