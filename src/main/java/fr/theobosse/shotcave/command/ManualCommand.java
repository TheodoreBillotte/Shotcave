package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.manager.GameEntityModuleManager;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.entity.module.EquipmentEntityModule;
import fr.theobosse.shotcave.tool.Configs;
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
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ManualCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        UIContext context = new UIContext(player, 6, Text.get("ui.manual.title"));

        // Header
        UIArea header = context.getBody().addChild(
                new UIArea(context, 0, 0, 9, 1, new ItemStack(Material.LIGHT_BLUE_STAINED_GLASS_PANE))
        );
        UIButton buttonWeapon  = header.addChild(new UIButton(context, 0, 0, getRenamedItem(Material.WOODEN_HOE, 1, "Weapons")));
        UIButton buttonArmor   = header.addChild(new UIButton(context, 1, 0, getRenamedItem(Material.LEATHER_CHESTPLATE, 1, "Armors")));
        UIButton buttonEnemies = header.addChild(new UIButton(context, 2, 0, getRenamedItem(Material.ZOMBIE_HEAD, 1, "Enemies")));

        // Viewer pages
        UIArea weapons = getConfigNavigator(context, "weapons", (str) -> WeaponConfigManager.getWeaponStatic(str).build(), false);
        UIArea armors = getConfigNavigator(context, "armors", (str) -> ArmorManager.getArmor(str).build(), true);
        UIArea enemies = getConfigNavigator(context, "entities", (str) -> {
            IMobConfig config = MobConfigManager.getMobConfigStatic(str);
            if (config == null)
                return new ItemStack(Material.BARRIER);
            EquipmentEntityModule equipmentModule = (EquipmentEntityModule) config.getModules()
                    .stream()
                    .filter(module -> module instanceof EquipmentEntityModule)
                    .findFirst()
                    .orElse(null);

            ItemStack icon;
            boolean nonNullEquipment = equipmentModule != null && equipmentModule.getEquipment() != null;
            if (nonNullEquipment
                    && equipmentModule.getEquipment().getHelmet() != null
                    && equipmentModule.getEquipment().getHelmet().getType().equals(Material.PLAYER_HEAD)) {
                icon = equipmentModule.getEquipment().getHelmet();
            } else {
                icon = new ItemStack(Material.ZOMBIE_HEAD);
            }

            ItemMeta itemMeta = icon.getItemMeta();
            assert itemMeta != null;
            itemMeta.setDisplayName("§f" + MobConfigManager.getMobConfigStatic(str).getName());
            icon.setItemMeta(itemMeta);
            return icon;
        }, false);

        UITabber tabber = context.getBody().addChild(new UITabber(context, 0, 1, 9, 5));
        tabber.connectButton(buttonWeapon, weapons);
        tabber.connectButton(buttonArmor, armors);
        tabber.connectButton(buttonEnemies, enemies);
        tabber.setCurrentTab(0);

        context.draw();
        context.openInventory(player);

        return true;
    }

    private static UIArea getConfigNavigator(UIContext context, String configName, Function<String, ItemStack> builder, boolean vertical) {
        YamlConfiguration manualConfig = Configs.getConfig("manual");

        UIArea navigator = context.addElement(new UIArea(context, 0, 0, 9, 5, new ItemStack(Material.WHITE_STAINED_GLASS_PANE)));
        // Viewer tabber
        ArrayList<UIArea> pages = new ArrayList<>();
        int pageW = 9;
        int pageH = 4;
        int pageArea = pageW * pageH;
        {
            YamlConfiguration config = Configs.getConfig(configName);
            if (config == null) {
                return navigator;
            }

            List<String> keys = manualConfig.getStringList(configName);
            UIArea page = null;
            for (int i = 0; i < keys.size(); i++) {
                if (i % pageArea == 0) {
                    page = new UIArea(context, 0, 0, pageW, pageH, null);
                    context.addElement(page);
                    pages.add(page);
                }
                String key = keys.get(i);
                Vector2i pos = UIUtil.slotToPosition(i % pageArea, vertical ? pageH : 9);
                if (vertical)
                    pos = new Vector2i(pos.y, pos.x);
                page.addChild(new UIArea(context, pos.x, pos.y, builder.apply(key)));
            }
        }
        UIAnimatedTabber pagesTabber = new UIAnimatedTabber(context, 0, 0, 9, 4);
        pagesTabber.addTabs(pages);
        pagesTabber.initTabs();
//        pagesTabber.setCurrentTab(0);
        navigator.addChild(pagesTabber);

        // Bottom Navbar
        UIArea navbar = new UIArea(context, 0, pageH, 9, 1, new ItemStack(Material.LIGHT_BLUE_STAINED_GLASS_PANE));
        navigator.addChild(navbar);
        {
            UIArea counter = new UIArea(context, 4, 0, new ItemStack(Material.PAPER));
            counter.setPreDraw(() -> {
                counter.setItemStack(getRenamedItem(
                        Material.PAPER, pagesTabber.getCurrentTabIndex()+1,
                        Text.format("ui.manual.count", pagesTabber.getCurrentTabIndex()+1, pagesTabber.getTabs().size())
                ));
            });

            UIButton prevButton = new UIButton(context, 3, 0, getRenamedItem(Material.ARROW, 1, Text.get("ui.manual.prev")));
            UIButton nextButton = new UIButton(context, 5, 0, getRenamedItem(Material.ARROW, 1, Text.get("ui.manual.next")));
            prevButton.setOnClick(pagesTabber::prevTab);
            nextButton.setOnClick(pagesTabber::nextTab);
            navbar.addChild(prevButton);
            navbar.addChild(nextButton);
            navbar.addChild(counter);
        }

        return navigator;
    }

    private static ItemStack getRenamedItem(Material material, int amount, String name) {
        ItemStack itemStack = new ItemStack(material, amount);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null)
            return itemStack;

        itemMeta.setDisplayName("§r" + name);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
}
