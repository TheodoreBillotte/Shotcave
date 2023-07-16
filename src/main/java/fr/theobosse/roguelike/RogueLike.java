package fr.theobosse.roguelike;

import fr.theobosse.roguelike.commands.*;
import fr.theobosse.roguelike.events.AmmoEvent;
import fr.theobosse.roguelike.events.EnemiesEvent;
import fr.theobosse.roguelike.events.LootCrateEvent;
import fr.theobosse.roguelike.events.WeaponEvent;
import fr.theobosse.roguelike.game.Enemy;
import fr.theobosse.roguelike.game.level.Level;
import fr.theobosse.roguelike.game.LootCrate;
import fr.theobosse.roguelike.game.weapons.Weapon;
import fr.theobosse.roguelike.gui.PlayerDataGUI;
import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class RogueLike extends JavaPlugin {

    public static RogueLike instance;

    @Override
    public void onEnable() {
        instance = this;
        PluginManager pm = getServer().getPluginManager();

        // CONFIGS
        RogueLike.instance.saveResource("weapons.yml", true);
        RogueLike.instance.saveResource("mobs.yml", true);
        RogueLike.instance.saveResource("loots.yml", true);
        Configs.register("weapons");
        Configs.register("mobs");
        Configs.register("loots");
        Configs.register("levels");
        Configs.load();

        // LOAD CLASSES
        LootCrate.load();
        Enemy.load();
        Weapon.load();
        Level.load();

        // COMMANDS
        getCommand("lootcrate").setExecutor(new LootCrateCommand());
        getCommand("weapon").setExecutor(new WeaponCommand());
        getCommand("ammo").setExecutor(new AmmoCommand());
        getCommand("mob").setExecutor(new MobCommand());
        getCommand("generate").setExecutor(new GenerationCommand());
        getCommand("room").setExecutor(new RoomCommand());

        // Autocompletion
        getCommand("lootcrate").setTabCompleter(new LootCrateCommand());
        getCommand("weapon").setTabCompleter(new WeaponCommand());
        getCommand("mob").setTabCompleter(new MobCommand());

        // EVENTS
        pm.registerEvents(new LootCrateEvent(), this);
        pm.registerEvents(new EnemiesEvent(), this);
        pm.registerEvents(new AmmoEvent(), this);
        pm.registerEvents(new WeaponEvent(), this);

        new PlayerDataGUI().runTaskTimer(this, 0L, 2L);
    }
}
