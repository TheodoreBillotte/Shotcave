package fr.theobosse.shotcave.command;

import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.entity.module.actions.EquipmentEntityModule;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.tool.SkullCreator;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.menu.*;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Logger;

public class ManualCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        UIContext context = new UIContext(player, 6, Text.get("ui.manual.title"));

        // Header
        UIArea header = context.getBody().addChild(new UIArea(context, 0, 0, 9, 1, Material.LIGHT_BLUE_STAINED_GLASS_PANE));
        UIButton buttonWeapon  = header.addChild(new UIButton(context, 0, 0, getRenamedItem(Material.WOODEN_HOE, 1, "Weapons")));
        UIButton buttonArmor   = header.addChild(new UIButton(context, 1, 0, getRenamedItem(Material.LEATHER_CHESTPLATE, 1, "Armors")));
        UIButton buttonEnemies = header.addChild(new UIButton(context, 2, 0, getRenamedItem(Material.ZOMBIE_HEAD, 1, "Enemies")));

        // Viewer pages
        UIArea weapons = getConfigNavigator(context, "weapons", (str) -> WeaponConfigManager.getWeaponStatic(str).build(), false, true);
        UIArea armors = getConfigNavigator(context, "armors", (str) -> ArmorManager.getArmor(str).build(), true, true);
        UIArea enemies = getConfigNavigator(context, "entities", ManualCommand::getEnemyIcon, false, false);

        UITabber tabber = context.getBody().addChild(new UITabber(context, 0, 1, 9, 5));
        tabber.connectButton(buttonWeapon, weapons);
        tabber.connectButton(buttonArmor, armors);
        tabber.connectButton(buttonEnemies, enemies);
        tabber.setCurrentTab(0);

        context.draw();
        context.openInventory(player);

        return true;
    }

    @NotNull
    private static ItemStack getEnemyIcon(String str) {
        IMobConfig config = MobConfigManager.getMobConfigStatic(str);
        if (config == null)
            return getRenamedItem(Material.BARRIER, 1, str);
        ItemStack icon;

        EquipmentEntityModule equipmentModule = (EquipmentEntityModule) config.getModules()
                .stream()
                .filter(module -> module instanceof EquipmentEntityModule)
                .findFirst()
                .orElse(null);
        boolean nonNullEquipment = equipmentModule != null && equipmentModule.getEquipment() != null;

        if (config.getIcon() != null) {
            icon = config.getIcon();
        } else if (nonNullEquipment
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
    }

    private static UIArea getConfigNavigator(UIContext context, String configName, Function<String, ItemStack> builder, boolean vertical, boolean giveItemIfOp) {
        // Viewer tabber
        UIArea navigator = context.addElement(new UIArea(context, 0, 0, 9, 5, Material.WHITE_STAINED_GLASS_PANE));
        int pageW = 9;
        int pageH = 4;
        int pageArea = pageW * pageH;

        // Load configs
        YamlConfiguration manualConfig = Configs.getConfig("manual");
        YamlConfiguration config = Configs.getConfig(configName);
        if (config == null || manualConfig == null)
            return navigator;

        // Add items to list
        ConfigurationSection categories = manualConfig.getConfigurationSection(configName);
        UIList page = new UIList(context, 0, 0, 9, 4, vertical);

//        page = addDebugContent(context, vertical);

        for (String categName: categories.getKeys(false)) {
            UIList listItem = vertical ? new UIList(context, 0, 0, 1, 4, true) : new UIList(context, 0, 0, 9, 1, false);
            for (String key: categories.getStringList(categName)) {
                ItemStack icon = builder.apply(key);
                listItem.addItem(new UIButton(context, icon, () -> {
                    if (giveItemIfOp && context.getPlayer().isOp())
                        context.getPlayer().getInventory().addItem(icon);
                }));
            }
            page.addItem(listItem, true);
        }

        LoggerUtil.broadcast("vertical " + vertical + " w = " + page.getWidth() + " h = " + page.getHeight());
        UIScrollable scrollViewer = new UIScrollable(context, 0, 0, 9, 4, page, !vertical);

        navigator.addChild(scrollViewer);

        // Bottom Navbar
        UIArea navbar = new UIArea(context, 0, pageH, 9, 1, Material.LIGHT_BLUE_STAINED_GLASS_PANE);
        navigator.addChild(navbar);
        {
            UIArea counter = new UIArea(context, 4, 0, Material.PAPER);
            counter.setPreDraw(() -> {
                counter.setItemStack(getRenamedItem(
                        Material.PAPER, scrollViewer.getCurrentPage()+1,
                        Text.format("ui.manual.count", scrollViewer.getCurrentPage()+1, scrollViewer.getNumberOfPages())
                ));
            });

            ItemStack prevIcon = getRenamedItem(SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzdhZWU5YTc1YmYwZGY3ODk3MTgzMDE1Y2NhMGIyYTdkNzU1YzYzMzg4ZmYwMTc1MmQ1ZjQ0MTlmYzY0NSJ9fX0="), Text.get("ui.manual.prev"));
            ItemStack nextIcon = getRenamedItem(SkullCreator.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjgyYWQxYjljYjRkZDIxMjU5YzBkNzVhYTMxNWZmMzg5YzNjZWY3NTJiZTM5NDkzMzgxNjRiYWM4NGE5NmUifX19"), Text.get("ui.manual.next"));

//            addDebugButtons(context, scrollViewer, navbar);

            UIButton prevButton = new UIButton(context, 3, 0, prevIcon);
            UIButton nextButton = new UIButton(context, 5, 0, nextIcon);
            prevButton.setPreDraw(() -> {
                prevButton.setItemStack(scrollViewer.canFlipToPrevPage() ? prevIcon : null);
            });
            nextButton.setPreDraw(() -> {
                prevButton.setItemStack(scrollViewer.canFlipToNextPage() ? nextIcon : null);
            });
            prevButton.setOnClick(scrollViewer::prevPage);
            nextButton.setOnClick(scrollViewer::nextPage);
            navbar.addChild(prevButton);
            navbar.addChild(nextButton);
            navbar.addChild(counter);
        }

        return navigator;
    }

    private static ItemStack getRenamedItem(Material material, int amount, String name) {
        return getRenamedItem(new ItemStack(material, amount), name);
    }

    private static ItemStack getRenamedItem(ItemStack itemStack, String name) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null)
            return itemStack;

        itemMeta.setDisplayName("§r" + name);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private static void addDebugButtons(UIContext context, UIScrollable scrollViewer, UIArea navbar) {
        UIButton upButton = new UIButton(context, 0, 0, Material.FIREWORK_ROCKET);
        UIButton downButton = new UIButton(context, 1, 0, Material.HOPPER);
        UIButton leftButton = new UIButton(context, 7, 0, Material.LILY_OF_THE_VALLEY);
        UIButton rightButton = new UIButton(context, 8, 0, Material.ARROW);
        upButton.setOnClick(() -> {
            scrollViewer.getContent().setPosition(new Vector2i(scrollViewer.getContent().getPosition().x, scrollViewer.getContent().getPosition().y - 1)); context.draw();});
        downButton.setOnClick(() -> {
            scrollViewer.getContent().setPosition(new Vector2i(scrollViewer.getContent().getPosition().x, scrollViewer.getContent().getPosition().y + 1)); context.draw();});
        leftButton.setOnClick(() -> {
            scrollViewer.getContent().setPosition(new Vector2i(scrollViewer.getContent().getPosition().x - 1, scrollViewer.getContent().getPosition().y)); context.draw();});
        rightButton.setOnClick(() -> {
            scrollViewer.getContent().setPosition(new Vector2i(scrollViewer.getContent().getPosition().x + 1, scrollViewer.getContent().getPosition().y)); context.draw();});
        navbar.addChild(leftButton);
        navbar.addChild(rightButton);
        navbar.addChild(upButton);
        navbar.addChild(downButton);
    }

    @NotNull
    private static UIList addDebugContent(UIContext context, boolean vertical) {
        UIList page;
        page = new UIList(context, 0, 0, 9, 4, vertical);
        GameMath math = new GameMath(new Random());
        for (int i = 0; i < 23; i++) {
            page.addItem(new UIArea(context, 0, 0, (vertical ? 1+i : 4), (vertical ? math.randInt(1,4) : 1+i),
                    switch (i % 10) {
                        case 0 -> Material.RED_DYE;
                        case 1 -> Material.ORANGE_DYE;
                        case 2 -> Material.YELLOW_DYE;
                        case 3 -> Material.LIME_DYE;
                        case 4 -> Material.GREEN_DYE;
                        case 5 -> Material.LIGHT_BLUE_DYE;
                        case 6 -> Material.CYAN_DYE;
                        case 7 -> Material.BLUE_DYE;
                        case 8 -> Material.PURPLE_DYE;
                        case 9 -> Material.MAGENTA_DYE;
                        default -> Material.ZOMBIE_HEAD;
                    }));
        }
        return page;
    }
}
