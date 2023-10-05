package fr.theobosse.roguelike;

import fr.theobosse.roguelike.commands.*;
import fr.theobosse.roguelike.events.*;
import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.generators.Dungeoner;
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
import net.minecraft.world.level.storage.loot.LootContext;
import org.bukkit.entity.EntityType;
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
        Generators.addGenerator("DUNGEONER", Dungeoner.class);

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

        // COMMANDS
        Objects.requireNonNull(getCommand("language")).setExecutor(new LanguageCommand());
        Objects.requireNonNull(getCommand("lootcrate")).setExecutor(new LootCrateCommand());
        Objects.requireNonNull(getCommand("weapon")).setExecutor(new WeaponCommand());
        Objects.requireNonNull(getCommand("armor")).setExecutor(new ArmorCommand());
        Objects.requireNonNull(getCommand("ammo")).setExecutor(new AmmoCommand());
        Objects.requireNonNull(getCommand("health")).setExecutor(new HealthCommand());
        Objects.requireNonNull(getCommand("money")).setExecutor(new MoneyCommand());
        Objects.requireNonNull(getCommand("feed")).setExecutor(new FeedCommand());
        Objects.requireNonNull(getCommand("mob")).setExecutor(new MobCommand());
        Objects.requireNonNull(getCommand("generate")).setExecutor(new GenerationCommand());
        Objects.requireNonNull(getCommand("room")).setExecutor(new RoomCommand());
        Objects.requireNonNull(getCommand("purge")).setExecutor(new PurgeCommand());
        Objects.requireNonNull(getCommand("spawner")).setExecutor(new SpawnerCommand());
        Objects.requireNonNull(getCommand("game")).setExecutor(new GameCommand());
        Objects.requireNonNull(getCommand("player")).setExecutor(new PlayerCommand());
        Objects.requireNonNull(getCommand("rlrl")).setExecutor(new RLReloadCommand());
        Objects.requireNonNull(getCommand("test")).setExecutor(new TestCommand());
        Objects.requireNonNull(getCommand("shopdisplay")).setExecutor(new ShopDisplayCommand());
        Objects.requireNonNull(getCommand("key")).setExecutor(new KeyCommand());
        Objects.requireNonNull(getCommand("loottable")).setExecutor(new LootTableCommand());

        // Autocompletion
        Objects.requireNonNull(getCommand("lootcrate")).setTabCompleter(new LootCrateCommand());
        Objects.requireNonNull(getCommand("weapon")).setTabCompleter(new WeaponCommand());
        Objects.requireNonNull(getCommand("armor")).setTabCompleter(new ArmorCommand());
        Objects.requireNonNull(getCommand("mob")).setTabCompleter(new MobCommand());
        Objects.requireNonNull(getCommand("spawner")).setTabCompleter(new MobCommand());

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
}
