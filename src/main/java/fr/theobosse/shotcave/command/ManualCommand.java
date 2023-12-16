package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.tool.UIUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.UIManager;
import fr.theobosse.shotcave.ui.menu.*;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

public class ManualCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        UIContext context = new UIContext(player, 5, "manual");

        UIElement area1 = context.getBody().addChild(
            new UIArea(0, 0, 4, 5, new ItemStack(Material.RED_STAINED_GLASS_PANE))
        );
        area1.addChild(new UIButton(2, 2, 2, 2, new ItemStack(Material.DIAMOND), () -> {
            LoggerUtil.broadcast("HI 1.1");
        }));
        area1.addChild(new UIButton(1, 1, 2, 1, new ItemStack(Material.EMERALD), () -> {
            LoggerUtil.broadcast("HI 1.2");
        }));

        UIElement area2 = context.getBody().addChild(
                new UIArea(6, 0, 4, 4, new ItemStack(Material.LIME_STAINED_GLASS_PANE))
        );
        area2.addChild(new UIButton(0, 0, 2, 2, new ItemStack(Material.REDSTONE), () -> {
            LoggerUtil.broadcast("HI 2.1");
        }));
        area2.addChild(new UIButton(1, 1, 2, 1, new ItemStack(Material.LAPIS_LAZULI), () -> {
            LoggerUtil.broadcast("HI 2.2");
        }));

        /*
         1 1 1 1 . . R R 2 (2)
         1 E E 1 . . R E E (2)
         1 1 D D . . 2 2 2 (2)
         1 1 D D . . 2 2 2 (2)
         1 1 1 1 . . . . .

         */

        context.draw();
        context.openInventory(player);

        return true;
    }

//    context.getBody().addChild(
//                new UIArea(0, 0, 1, 1, new ItemStack(Material.RED_STAINED_GLASS_PANE))
//            );
//        context.getBody().addChild(
//                new UIArea(1, 0, 1, 1, new ItemStack(Material.ORANGE_STAINED_GLASS_PANE))
//            );
//        context.getBody().addChild(
//                new UIArea(2, 0, 1, 1, new ItemStack(Material.YELLOW_STAINED_GLASS_PANE))
//            );
//        context.getBody().addChild(
//                new UIArea(3, 0, 1, 1, new ItemStack(Material.LIME_STAINED_GLASS_PANE))
//            );
//        context.getBody().addChild(
//                new UIArea(0, 1, 1, 1, new ItemStack(Material.PURPLE_STAINED_GLASS_PANE))
//            );
//        context.getBody().addChild(
//                new UIArea(0, 2, 1, 1, new ItemStack(Material.BLUE_STAINED_GLASS_PANE))
//            );
}
