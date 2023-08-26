package fr.theobosse.roguelike;

import fr.theobosse.roguelike.commands.*;
import fr.theobosse.roguelike.events.*;
import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.generators.Generators;
import fr.theobosse.roguelike.generation.generators.Snake;
import fr.theobosse.roguelike.generation.generators.Traveler;
import fr.theobosse.roguelike.generation.generators.Dungeoner;
import fr.theobosse.roguelike.generation.roomblocks.*;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameMath;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class RogueLike extends JavaPlugin {

    public static RogueLike instance;

    private UIManager uiManager;

    @Override
    public void onEnable() {
        instance = this;
        PluginManager pm = getServer().getPluginManager();

        // ROOM BLOCKS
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

        // Autocompletion
        Objects.requireNonNull(getCommand("lootcrate")).setTabCompleter(new LootCrateCommand());
        Objects.requireNonNull(getCommand("weapon")).setTabCompleter(new WeaponCommand());
        Objects.requireNonNull(getCommand("armor")).setTabCompleter(new ArmorCommand());
        Objects.requireNonNull(getCommand("mob")).setTabCompleter(new MobCommand());
        Objects.requireNonNull(getCommand("spawner")).setTabCompleter(new MobCommand());

        // EVENTS
        pm.registerEvents(new GamePlayerEvent(), this);
        pm.registerEvents(new GhostEvent(), this);
        pm.registerEvents(new PlayerInventoryEvent(), this);
        pm.registerEvents(new LootCrateEvent(), this);
        pm.registerEvents(new EnemiesEvent(), this);
        pm.registerEvents(new CollectibleEvent(), this);
        pm.registerEvents(new WeaponEvent(), this);
        pm.registerEvents(new ProjectileLandingEvent(), this);
        pm.registerEvents(new TeleportEvent(), this);
        pm.registerEvents(new RetargetEvent(), this);

        UIManager.load();

        DebugUtil.broadcast("(3, 0, 3))  >> " + GameMath.clamp(3, 0, 3));
        DebugUtil.broadcast("(6, 0, 3))  >> " + GameMath.clamp(6, 0, 3));
        DebugUtil.broadcast("(-23, 0, 3) >> " + GameMath.clamp(-23, 0, 3));
        DebugUtil.broadcast("(0, 0, 3  >> " + GameMath.clamp(0, 0, 3));
        DebugUtil.broadcast("(2, 0, 3))  >> " + GameMath.clamp(2, 0, 3));
        DebugUtil.broadcast("(0, 0, 3))  >> " + GameMath.clamp(0, 0, 3));

        DebugUtil.broadcast("---------------");// + GameMath.clamp(0, 0, 3));

        DebugUtil.broadcast("(3.0, 0.0, 3.0))  >>  " + GameMath.clamp(3.0, 0.0, 3.0));
        DebugUtil.broadcast("(6.0, 0.0, 3.0))  >>  " + GameMath.clamp(6.0, 0.0, 3.0));
        DebugUtil.broadcast("(-23.0, 0.0, 3.0  >>  " + GameMath.clamp(-23.0, 0.0, 3.0));
        DebugUtil.broadcast("(0.0, 0.0, 3.0))  >>  " + GameMath.clamp(0.0, 0.0, 3.0));
        DebugUtil.broadcast("(2.0, 0.0, 3.0))  >>  " + GameMath.clamp(2.0, 0.0, 3.0));
        DebugUtil.broadcast("(0.0, 0.0, 3.0))  >>  " + GameMath.clamp(0.0, 0.0, 3.0));
        DebugUtil.broadcast("(0.0, -1.0, 1.0)  >>  " + GameMath.clamp(0.0, -1.0, 1.0));
        DebugUtil.broadcast("(-5.0, -1.0, 1.0  >>  " + GameMath.clamp(-5.0, -1.0, 1.0));
        DebugUtil.broadcast("(10.0, -1.0, 1.0  >>  " + GameMath.clamp(10.0, -1.0, 1.0));
    }
}
