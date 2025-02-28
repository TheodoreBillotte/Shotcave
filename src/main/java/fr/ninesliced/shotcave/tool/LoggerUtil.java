package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.Shotcave;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.logging.Level;

public class LoggerUtil {
    public static void broadcast(String msg) {
        info("[Broadcast] " + msg);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(msg);
        }
        //Bukkit.broadcastMessage(msg);
    }

    public static void warning(String msg) {
        Shotcave.instance.getLogger().warning("/!\\: " + msg);
    }

    public static void warnSenderAndLogger(CommandSender sender, String msg) {
        sender.sendMessage(msg);
        LoggerUtil.warning(msg);
    }

    public static void info(String msg) {
        Shotcave.instance.getLogger().info("INFO: " + msg);
    }

    public static void log(Level level, String msg) {
        Shotcave.instance.getLogger().log(level, msg);
    }
}
