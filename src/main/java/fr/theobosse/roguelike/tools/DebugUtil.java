package fr.theobosse.roguelike.tools;

import fr.theobosse.roguelike.RogueLike;
import org.bukkit.Bukkit;

import java.util.logging.Level;

public class DebugUtil {
    public static void sendToAllPlayers(String msg) {
        Bukkit.broadcastMessage(msg);
    }

    public static void warning(String msg) {
        RogueLike.instance.getLogger().warning("WARNING: " + msg);
    }

    public static void info(String msg) {
        RogueLike.instance.getLogger().info(msg);
    }

    public static void log(Level level, String msg) {
        RogueLike.instance.getLogger().log(level, msg);
    }
}
