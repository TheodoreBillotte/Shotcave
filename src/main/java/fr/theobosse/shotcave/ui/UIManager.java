package fr.theobosse.shotcave.ui;

import fr.theobosse.shotcave.Shotcave;
import org.bukkit.entity.Player;


public class UIManager {
    private static UIRunnable runnable;

    public static void load() {
        runnable = new UIRunnable();
        runnable.runTaskTimer(Shotcave.instance, 0L, 5L);
    }

    public static void newNotification(Player player, String message) {
        runnable.newNotification(player, message);
    }


    public static String getBar(int value, int maxValue, int barSize) {
        return getBar(value, maxValue, barSize, "§f");
    }

    public static String getBar(int value, int maxValue, int barSize, String color) {
        return getBar(value, (double) maxValue, barSize, color);
    }

    public static String getBar(double value, double maxValue, int barSize) {
        return getBar(value, maxValue, barSize, "§f", "§0", "|", "|", "§f");
    }

    public static String getBar(double value, double maxValue, int barSize, String color) {
        return getBar(value, maxValue, barSize, color, "§0", "|", "|", color);
    }

    public static String getBar(double value, double maxValue, int barSize, String colorFilled, String colorEmpty,
                                String segmentFilled, String segmentEmpty) {
        return getBar(value, maxValue, barSize, colorFilled, colorEmpty, segmentFilled, segmentEmpty, segmentFilled);
    }

    public static String getBar(double value, double maxValue, int barSize, String colorFilled, String colorEmpty,
                                String segmentFilled, String segmentEmpty, String highlightColor) {
        double ratio = value / maxValue;
        int numBars = (int) Math.round(ratio * barSize);
        StringBuilder barStr = new StringBuilder(barSize);

        barStr.append(colorFilled);
        boolean changedColor = false;
        for (int i = 1; i <= barSize; i++) {
            if (i <= numBars) {
                if (i == numBars)
                    barStr.append(highlightColor);
                barStr.append(segmentFilled);
            } else {
                if (!changedColor)
                    barStr.append(colorEmpty);
                changedColor = true;
                barStr.append(segmentEmpty);
            }
        }
        return barStr.toString();
    }
}
