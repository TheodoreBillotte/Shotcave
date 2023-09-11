package fr.theobosse.roguelike.ui;

import fr.theobosse.roguelike.RogueLike;
import org.bukkit.entity.Player;


public class UIManager {
    private static UIRunnable runnable;

    public static void load() {
        runnable = new UIRunnable();
        runnable.runTaskTimer(RogueLike.instance, 0L, 5L);
    }

    public static void newNotification(Player player, String message) {
        runnable.newNotification(player, message);
    }


    public static String getBar(int value, int maxValue, int barSize) {
        return getBar(value, maxValue, barSize, "§f");
    }

    public static String getBar(int value, int maxValue, int barSize, String prefix) {
        return getBar(value, (double) maxValue, barSize, prefix);
    }

    public static String getBar(double value, double maxValue, int barSize) {
        return getBar(value, maxValue, barSize, "§f");
    }

    public static String getBar(double value, double maxValue, int barSize, String prefix) {
        double ratio = value / maxValue;
        int numBars = (int) Math.round(ratio * barSize);
        StringBuilder barStr = new StringBuilder(barSize);

        //barStr.append("[");
        for (int i = 1; i <= barSize; i++) {
            if (i <= numBars) {
                barStr.append(prefix).append("|");//"▊");
            } else {
                barStr.append("§0|");
            }
        }
        //barStr.append("§f]");
        return barStr.toString();
    }
}
