package fr.theobosse.roguelike;

import fr.theobosse.roguelike.commands.*;
import fr.theobosse.roguelike.events.*;
import fr.theobosse.roguelike.game.GameScoreboardManager;
import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.generators.Generators;
import fr.theobosse.roguelike.generation.generators.Snake;
import fr.theobosse.roguelike.generation.generators.Traveler;
import fr.theobosse.roguelike.generation.generators.Tunneler;
import fr.theobosse.roguelike.generation.roomblocks.*;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.translation.Language;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.*;

import java.util.Collection;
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
        Generators.addGenerator("TUNNELER", Tunneler.class);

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
        GameScoreboardManager.load();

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
    }
}
