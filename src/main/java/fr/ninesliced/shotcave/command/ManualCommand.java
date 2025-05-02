package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.object.module.actions.entity.EquipmentEntityModule;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.ItemUtil;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.element.*;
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

import java.util.Random;
import java.util.function.Function;

public class ManualCommand implements CommandExecutor {
    public static ItemStack ICON_WEAPONS = ItemUtil.renameItem(Material.WOODEN_HOE, "Weapons");
    public static ItemStack ICON_ARMORS = ItemUtil.renameItem(Material.LEATHER_CHESTPLATE, "Armors");
    public static ItemStack ICON_ENEMIES = ItemUtil.renameItem(Material.ZOMBIE_HEAD, "Enemies");

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        boolean isDebug = player.isOp();

        UIContext context = new UIContext(player, 6, Text.get("ui.manual.title"));

        // Header
        UIArea header = context.getBody().addChild(new UIArea(context, 0, 0, 9, 1, ItemUtil.ICON_BG_PRIMARY));
        UIButton buttonWeapon  = header.addChild(new UIButton(context, 0, 0, ICON_WEAPONS));
        UIButton buttonArmor   = header.addChild(new UIButton(context, 1, 0, ICON_ARMORS));
        UIButton buttonEnemies = header.addChild(new UIButton(context, 2, 0, ICON_ENEMIES));

        IGame game = GameManager.getInstance().getGame(player);

        // Viewer pages
        UIArea weapons = getConfigNavigator(context, "weapons", (str) -> WeaponConfigManager.getInstance().getWeapon(str).build(game, true).getItem(), false, true);
        UIArea armors = getConfigNavigator(context, "armors", (str) -> ArmorManager.getInstance().getArmor(str).build(null).getItem(), true, true);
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
        IMobConfig config = MobConfigManager.getInstance().getMobConfig(str);
        if (config == null)
            return ItemUtil.renameItem(Material.BARRIER, 1, str);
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
                && equipmentModule.getEquipment().getHelmet(null) != null
                && equipmentModule.getEquipment().getHelmet(null).getType().equals(Material.PLAYER_HEAD)) {
            icon = equipmentModule.getEquipment().getHelmet(null);
        } else {
            icon = new ItemStack(Material.ZOMBIE_HEAD);
        }

        ItemMeta itemMeta = icon.getItemMeta();
        assert itemMeta != null;
        itemMeta.setDisplayName("§f" + MobConfigManager.getInstance().getMobConfig(str).getName());
        icon.setItemMeta(itemMeta);
        return icon;
    }

    private static UIArea getConfigNavigator(UIContext context, String configName, Function<String, ItemStack> builder, boolean vertical, boolean giveItemIfOp) {
        // Viewer tabber
        UIArea navigator = context.addElement(new UIArea(context, 0, 0, 9, 5, ItemUtil.ICON_BG_BLANK));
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
            page.addItem(listItem);
        }

        UIScrollable scrollViewer = new UIScrollable(context, 0, 0, 9, 4, page, !vertical);

        navigator.addChild(scrollViewer);

        // Bottom Navbar
        UIArea navbar = new UIArea(context, 0, pageH, 9, 1, ItemUtil.ICON_BG_PRIMARY);
        navigator.addChild(navbar);

        // Navbar buttons
        UIArea counter = new UIArea(context, 4, 0, Material.PAPER);
        counter.setPreDraw(() -> {
            counter.setItemStack(ItemUtil.renameItem(
                    Material.PAPER, scrollViewer.getCurrentPage()+1,
                    Text.format("ui.manual.count", scrollViewer.getCurrentPage()+1, scrollViewer.getNumberOfPages())
            ));
        });

        UIButton prevButton = new UIButton(context, 3, 0, ItemUtil.ICON_PREV);
        UIButton nextButton = new UIButton(context, 5, 0, ItemUtil.ICON_NEXT);
        prevButton.setPreDraw(() -> {
            prevButton.setItemStack(scrollViewer.canFlipToPrevPage() ? ItemUtil.ICON_PREV : null);
        });
        nextButton.setPreDraw(() -> {
            nextButton.setItemStack(scrollViewer.canFlipToNextPage() ? ItemUtil.ICON_NEXT : null);
        });
        prevButton.setOnClick(scrollViewer::prevPage);
        nextButton.setOnClick(scrollViewer::nextPage);
        navbar.addChild(prevButton);
        navbar.addChild(nextButton);
        navbar.addChild(counter);

        return navigator;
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
