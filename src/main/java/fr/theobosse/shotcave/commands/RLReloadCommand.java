package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.game.GameStructure;
import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.objects.collectibles.Collectible;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.Configs;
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
        MobConfigManager.load();
        Weapon.load();
        LootCrate.load();
        Level.load();
        GameStructure.load();
        commandSender.sendMessage("§aConfigs reloaded !");
        return true;
    }
}
