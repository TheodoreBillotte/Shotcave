package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.GameStructure;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class RLReloadCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        commandSender.sendMessage("§aReloading configs...");
        // Reload config files
        Configs.load();

        // Reload all util classes
        Collectible.load();
        Armor.load();
        Enemy.load();
        Weapon.load();
        LootCrate.load();
        Level.load();
        GameStructure.load();
        commandSender.sendMessage("§aConfigs reloaded !");
        return true;
    }
}
