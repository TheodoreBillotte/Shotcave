package fr.theobosse.roguelike;

import fr.theobosse.roguelike.commands.*;
import fr.theobosse.roguelike.commands.shotcave.CommandBuilder;
import fr.theobosse.roguelike.commands.shotcave.ShotCaveCommand;
import fr.theobosse.roguelike.events.*;
import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.generators.Generators;
import fr.theobosse.roguelike.generation.generators.Snake;
import fr.theobosse.roguelike.generation.generators.Traveler;
import fr.theobosse.roguelike.generation.roomblocks.*;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.lootcrates.LootCrate;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class RogueLike extends JavaPlugin {

    public static RogueLike instance;

    @Override
    public void onEnable() {
        instance = this;
        PluginManager pm = getServer().getPluginManager();

        // ROOM BLOCKS
        RoomBlocks.register(new ShopDisplayBlock());
        RoomBlocks.register(new SpawnerBlock());
        RoomBlocks.register(new LootcrateBlock());
        RoomBlocks.register(new MinecraftBlock());
        RoomBlocks.register(new SkullBlock());

        // GENERATORS
        Generators.addGenerator("TRAVELER", Traveler.class);
        Generators.addGenerator("SNAKE", Snake.class);

        // CONFIGS
        Text.registerTranslationFile("en");
        Text.registerTranslationFile("fr");
        Configs.register("weapons");
        Configs.register("armors");
        Configs.register("mobs");
        Configs.register("loots");
        Configs.register("levels");
        Configs.register("loot-crates");
        Configs.register("games");
        Configs.load();

        // LOAD CLASSES
        Text.load("en");
        Collectible.load();
        Armor.load();
        Enemy.load();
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
        pm.registerEvents(new PlayerInventoryEvent(), this);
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
        GameManager.getGames().forEach((name, game) -> game.end(true));
    }

    private void setupShotCaveCommand() {
        ShotCaveCommand.registerCommand(new CommandBuilder("help")
                .setUsage("/shotcave help [page]")
                .setDescription("Show help message")
                .setPermission("shotcave.help")
                .setCommandExecutor(new HelpCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("weapon")
                .setUsage("/shotcave weapon <weapon>")
                .setDescription("Give specific weapon to a player")
                .setPermission("shotcave.weapon")
                .setCommandExecutor(new WeaponCommand())
                .setTabCompleter(new WeaponCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("armor")
                .setUsage("/shotcave armor <armor>")
                .setDescription("Give specific armor to a player")
                .setPermission("shotcave.armor")
                .setCommandExecutor(new ArmorCommand())
                .setTabCompleter(new ArmorCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("ammo")
                .setUsage("/shotcave ammo <amount> [@drop]")
                .setDescription("Give ammo to a player")
                .setPermission("shotcave.ammo")
                .setCommandExecutor(new AmmoCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("mob")
                .setUsage("/shotcave mob <mob> <amount>")
                .setDescription("Spawn a custom mob")
                .setPermission("shotcave.mob")
                .setCommandExecutor(new MobCommand())
                .setTabCompleter(new MobCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("lootcrate")
                .setUsage("/shotcave lootcrate <lootcrate>")
                .setDescription("Spawn loot crate at your location")
                .setPermission("shotcave.lootcrate")
                .setCommandExecutor(new LootCrateCommand())
                .setTabCompleter(new LootCrateCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("health")
                .setUsage("/shotcave health <amount> [@drop]")
                .setDescription("Give health or drop it at your location")
                .setPermission("shotcave.health")
                .setCommandExecutor(new HealthCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("money")
                .setUsage("/shotcave money <amount> [@drop]")
                .setDescription("Give money or drop it at your location")
                .setPermission("shotcave.money")
                .setCommandExecutor(new MoneyCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("feed")
                .setUsage("/shotcave feed <amount> [@drop]")
                .setDescription("Give food or drop it at your location")
                .setPermission("shotcave.feed")
                .setCommandExecutor(new FeedCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("spawner")
                .setUsage("/shotcave spawner <mob>")
                .setDescription("Spawn a spawner where you are looking at")
                .setPermission("shotcave.spawner")
                .setCommandExecutor(new SpawnerCommand())
                .setTabCompleter(new MobCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("room")
                .setUsage("/shotcave room <room> <group_name> <room_type>")
                .setDescription("Add a room to a group configuration")
                .setPermission("shotcave.room")
                .setCommandExecutor(new RoomCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("purge")
                .setUsage("/shotcave purge")
                .setDescription("Purge all entities in the world")
                .setPermission("shotcave.purge")
                .setCommandExecutor(new PurgeCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("game")
                .setUsage("/shotcave game <game> <command>")
                .setDescription("Manage games")
                .setPermission("shotcave.game")
                .setCommandExecutor(new GameCommand())
                .setTabCompleter(new GameCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("player")
                .setUsage("/shotcave player <player> <command>")
                .setDescription("Manage players")
                .setPermission("shotcave.player")
                .setCommandExecutor(new PlayerCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("reload")
                .setUsage("/shotcave reload")
                .setDescription("Reload the plugin")
                .setPermission("shotcave.reload")
                .setCommandExecutor(new RLReloadCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("language")
                .setUsage("/shotcave language <language>")
                .setDescription("Change the language")
                .setPermission("shotcave.language")
                .setCommandExecutor(new LanguageCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("shopdisplay")
                .setUsage("/shotcave shopdisplay <shopdisplay>")
                .setDescription("Spawn a shop display at your location")
                .setPermission("shotcave.shopdisplay")
                .setCommandExecutor(new ShopDisplayCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("key")
                .setUsage("/shotcave key [@drop]")
                .setDescription("Give a key to a player")
                .setPermission("shotcave.key")
                .setCommandExecutor(new KeyCommand())
        );

        ShotCaveCommand.registerCommand(new CommandBuilder("loottable")
                .setUsage("/shotcave loottable <loottable>")
                .setDescription("Spawn a loottable at your location")
                .setPermission("shotcave.loottable")
                .setCommandExecutor(new LootTableCommand())
        );
    }
}
