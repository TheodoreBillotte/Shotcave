package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.ArmorManager;
import fr.theobosse.shotcave.api.manager.GameEntityModuleManager;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.game.GameStructure;
import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class ReloadCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        commandSender.sendMessage("§aReloading configs...");
        // Reload config files
        Configs.load();

        // Reload all util classes
        Text.load();
        CollectibleManager.load();
        ArmorManager.load();
        MobConfigManager.load();
        WeaponConfigManager.load();
        LootCrate.load();
        Level.load();
        GameStructure.load();
        GameEntityModuleManager.load();
        commandSender.sendMessage("§aConfigs reloaded !");
        return true;
    }
}
