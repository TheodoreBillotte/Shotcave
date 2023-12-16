package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.tool.UIUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.menu.*;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import java.util.ArrayList;

public class ManualCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        UIContext context = new UIContext(player, 6, "manual");

        ArrayList<UIElement> tabs = new ArrayList<>();
        UITabber tabber = context.getBody().addChild(new UITabber(0, 1, 9, 4, tabs));

        UIArea header = context.getBody().addChild(
                new UIArea(0, 0, 9, 1, new ItemStack(Material.WHITE_STAINED_GLASS_PANE))
        );

        UIButton buttonWeapon  = header.addChild(new UIButton(0, 0, new ItemStack(Material.WOODEN_HOE)));
        UIButton buttonArmor   = header.addChild(new UIButton(1, 0, new ItemStack(Material.LEATHER_CHESTPLATE)));
        UIButton buttonEnemies = header.addChild(new UIButton(2, 0, new ItemStack(Material.ZOMBIE_HEAD)));
        tabber.connectButton(buttonWeapon, 0);
        tabber.connectButton(buttonArmor, 1);
        tabber.connectButton(buttonEnemies, 2);

        int i;
        UIArea weapons = context.addElement(new UIArea(0, 0, 9, 4, new ItemStack(Material.STONE_HOE)));
        YamlConfiguration config = Configs.getConfig("weapons");
        if (config != null) {
            i = 0;
            for (String wpName : config.getKeys(false)) {
                if (i > weapons.getArea())
                    continue;
                Vector2i pos = UIUtil.slotToPosition(i);
                weapons.addChild(new UIArea(pos.x, pos.y, WeaponConfigManager.getWeaponStatic(wpName).build()));
                i++;
            }
        }
        UIArea armors = context.addElement(new UIArea(0, 0, 9, 4, new ItemStack(Material.LEATHER_CHESTPLATE)));
        UIArea enemies = context.addElement(new UIArea(0, 0, 9, 4, new ItemStack(Material.ZOMBIE_HEAD)));

        tabs.add(weapons);
        tabs.add(armors);
        tabs.add(enemies);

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
