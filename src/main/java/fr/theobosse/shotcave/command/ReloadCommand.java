package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.Shotcave;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class ReloadCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        commandSender.sendMessage("§aReloading configs...");
        Shotcave.instance.load();
        commandSender.sendMessage("§aConfigs reloaded !");
        return true;
    }
}
