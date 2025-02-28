package fr.ninesliced.shotcave.ui;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.ui.element.UIContext;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;


public class UIManager {
    private static UIRunnable runnable;
    private static HashMap<Inventory, UIContext> contexts;

    public static void load() {
        contexts = new HashMap<>();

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
        TextBar bar = new TextBar();

        bar.setBarSize(barSize)
           .setColorFilled(colorFilled)
           .setColorEmpty(colorEmpty)
           .setSegmentFilled(segmentFilled)
           .setSegmentEmpty(segmentEmpty)
           .setHighlightColor(highlightColor);

        return bar.getString(value / maxValue);
    }

    public static HashMap<Inventory, UIContext> getContexts() {
        return contexts;
    }

    public static void newContext(UIContext context) {
        contexts.put(context.getInventory(), context);
    }

    public static UIContext getContext(Inventory inventory) {
        return contexts.get(inventory);
    }

    public static void removeContext(Inventory inventory) {
        contexts.remove(inventory);
    }
}
