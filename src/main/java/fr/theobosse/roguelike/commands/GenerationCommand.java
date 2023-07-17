package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.generation.Level;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class GenerationCommand implements CommandExecutor {


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cVous ne pouvez pas donner d'item à la console !");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage("§cFormat: /generation <donjon>");
            return true;
        }

        Level level = Level.getLevel(args[0]);
        if (level == null) {
            sender.sendMessage("§cLe donjon entré n'a pas été trouvé !");
            return true;
        }

        Player player = (Player) sender;
        player.sendMessage("§aGénération du donjon en cours...");
        level.getGenerator().generate(player.getLocation());
        player.sendMessage("§aGénération du donjon terminée !");
        return true;
    }
}
