package fr.theobosse.roguelike.tools;

import fr.theobosse.roguelike.RogueLike;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.logging.Level;

public class DebugUtil {
    public static void broadcast(String msg) {
        info("[Broadcast] " + msg);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(msg);
        }
        //Bukkit.broadcastMessage(msg);
    }

    public static void warning(String msg) {
        RogueLike.instance.getLogger().warning("/!\\: " + msg);
    }

    public static void warnSenderAndLogger(CommandSender sender, String msg) {
        sender.sendMessage(msg);
        DebugUtil.warning(msg);
    }

    public static void info(String msg) {
        RogueLike.instance.getLogger().info("INFO: " + msg);
    }

    public static void log(Level level, String msg) {
        RogueLike.instance.getLogger().log(level, msg);
    }
}
