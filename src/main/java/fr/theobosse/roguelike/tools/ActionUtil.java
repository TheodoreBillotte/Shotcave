package fr.theobosse.roguelike.tools;

import org.bukkit.event.block.Action;

public class ActionUtil {
  public static boolean isLeftClick(Action action) {
    return (action.equals(Action.LEFT_CLICK_BLOCK) ||
            action.equals(Action.LEFT_CLICK_AIR));
  }

  public static boolean isRightClick(Action action) {
    return (action.equals(Action.RIGHT_CLICK_BLOCK) ||
            action.equals(Action.RIGHT_CLICK_AIR));
  }
}
