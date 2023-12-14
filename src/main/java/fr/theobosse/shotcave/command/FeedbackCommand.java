package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class FeedbackCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        if (args.length == 0 && !player.isOp()) {
            player.sendMessage("command.feedback.error.no-message");
            return false;
        }

        YamlConfiguration feedback = Configs.getConfig("feedback");
        if (feedback == null) {
            player.sendMessage("command.feedback.error.no-file");
            return false;
        }

        if (args.length == 0) {
            player.sendMessage(Text.get("command.feedback.list.title"));

            Set<String> keys = feedback.getKeys(false);
            List<String> sortedKeys = keys.stream()
                    .sorted(Comparator.reverseOrder())
                    .limit(25)
                    .toList();

            for (String key : sortedKeys) {
                String message = feedback.getString(key);
                player.sendMessage("§7" + message);
            }

            return true;
        }

        String message = String.join(" ", args);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("Europe/Paris"));

        message = String.format("[%s %s] %s", simpleDateFormat.format(new Date()), player.getName(), message);
        feedback.set(System.currentTimeMillis() + "", message);
        Configs.save("feedback");
        player.sendMessage(Text.get("command.feedback.confirm"));

        return true;
    }

}
