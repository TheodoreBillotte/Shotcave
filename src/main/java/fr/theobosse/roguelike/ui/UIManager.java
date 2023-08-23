package fr.theobosse.roguelike.ui;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.translation.Text;
import java.util.Collection;
import java.util.HashMap;
import java.util.Queue;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.checkerframework.checker.guieffect.qual.UI;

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

  public static String getBar(int value, int maxValue, int barSize,
                              String prefix) {
    return getBar(value, (double)maxValue, barSize, prefix);
  }

  public static String getBar(double value, double maxValue, int barSize) {
    return getBar(value, maxValue, barSize, "§f");
  }

  public static String getBar(double value, double maxValue, int barSize,
                              String prefix) {
    double ratio = value / maxValue;
    int numBars = (int)Math.round(ratio * barSize);
    StringBuilder barStr = new StringBuilder(barSize);

    // barStr.append("[");
    for (int i = 1; i <= barSize; i++) {
      if (i <= numBars) {
        barStr.append(prefix).append("|"); //"▊");
      } else {
        barStr.append("§0|");
      }
    }
    // barStr.append("§f]");
    return barStr.toString();
  }
}
