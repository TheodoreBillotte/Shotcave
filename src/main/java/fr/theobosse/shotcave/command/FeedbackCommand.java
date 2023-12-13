package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.tool.Configs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class FeedbackCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage("§cCommand must run by a player!");
            return false;
        }

        if (args.length == 0 && !player.isOp()) {
            player.sendMessage("§cPlease specify a message.");
            return false;
        }

        YamlConfiguration feedback = Configs.getConfig("feedback");
        if (feedback == null) {
            player.sendMessage("§cFeedback file doesn't exist.");
            return false;
        }

        if (args.length == 0) {
            player.sendMessage("§aLast feedbacks:");

            Set<String> keys = feedback.getKeys(false);
            List<String> sortedKeys = keys.stream()
                    .sorted(Comparator.reverseOrder())
                    .limit(5)
                    .toList();

            for (String key : sortedKeys) {
                String message = feedback.getString(key);
                player.sendMessage("§7" + message);
            }

            return true;
        }

        String message = String.join(" ", args);
        message = "[" + player.getName() + "] " + message;
        feedback.set(System.currentTimeMillis() + "", message);
        Configs.save("feedback");
        player.sendMessage("§aThank you! Your feedback has been sent to the developers.");

        return true;
    }

}
