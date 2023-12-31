package fr.theobosse.shotcave.object;

import fr.theobosse.shotcave.api.event.player.GamePlayerBuyEvent;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.loots.ILootTableContainer;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.object.collectible.CollectInfo;
import fr.theobosse.shotcave.api.object.collectible.CollectMethod;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGamePlayer;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.object.collectible.Collectible;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.FloatingDisplay;
import fr.theobosse.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.UUID;

public class ShopDisplay {

    public ShopDisplay() {
    }

    public static IGameEntity spawn(IGame game, Location loc, ILootTableContainer lootTable, int price) {
        World world = loc.getWorld();
        assert world != null;

        Location bufferLoc = new Location(loc.getWorld(), 0, 30000, 0);
        ArrayList<IGameEntity> items = lootTable.dropRandomItems(game, bufferLoc, false);
        Item item;
        if (items.isEmpty()) {
            item = world.dropItem(bufferLoc, new ItemStack(Material.BARRIER));
            LoggerUtil.warning("ShopDisplay.spawn: the loot table '" + lootTable.getName() + "' dropped nothing, defaulting to a barrier item");
        } else {
            item = (Item) items.get(0).getEntity();
            for (int i = 2; i < items.size(); i++) {
                items.get(i).remove();
            }
        }

        item.teleport(loc);
        item.setPickupDelay(Integer.MAX_VALUE);
        item.setVelocity(new Vector(0, 0, 0));
        item.setGravity(false);
        item.setInvulnerable(true);
        item.setGlowing(true);

        DataContainer itemData = new DataContainer(item);

        String itemName = null;
        ItemMeta itemMeta = item.getItemStack().getItemMeta();
        if (itemMeta != null)
            itemName = itemMeta.getDisplayName();
        if (CollectibleManager.isValidCollectible(item)) {
            Collectible collectible = CollectibleManager.getCollectible(itemData.getString("collectible-id"));
            assert collectible != null;
            String name = collectible.getDroppedName(itemData.getInt("amount"));
            if (name != null) itemName = name;
        }

        itemData.setString("game", game.getName());
        itemData.setBoolean("is-shopdisplay", true);
        itemData.setBoolean("is-sold", false);
        itemData.setInt("price", price);

        IGameEntity gameItem = EntityManager.getGameEntityStatic(item);
        ArmorStand nameText = FloatingDisplay.spawnFollowingText(gameItem, new Vector3d(0, 0.65, 0), itemName);
        ArmorStand priceText = FloatingDisplay.spawnFollowingText(gameItem, new Vector3d(0, 0.4, 0), Text.format("money.label", price));
        itemData.setString("name-armor-stand-id", nameText.getUniqueId().toString());
        itemData.setString("price-armor-stand-id", priceText.getUniqueId().toString());
        return gameItem;
    }

    public static boolean isShopDisplay(@Nullable Entity entity) {
        // TODO: move this to GameEntity
        if (entity == null)
            return false;
        DataContainer data = new DataContainer(entity);
        return data.containsString("type") && data.getBoolean("is-shopdisplay");
    }

    public static boolean sell(Item item, Player buyer) {
        DataContainer itemData = new DataContainer(item);
        if (itemData.getBoolean("is-sold"))
            return false;

        int price = itemData.getInt("price");
        IGamePlayer gameBuyer = ShotcaveGameManager.getGamePlayerStatic(buyer);
        IGame game = gameBuyer.getGame();
        if (game == null) {
            UIManager.newNotification(buyer, Text.get("command.game.not-in-game"));
            return false;
        }

        if (!gameBuyer.isAlive() || game.getMoney() < price) {
            UIManager.newNotification(buyer, Text.get("ui.shop.not-enough-money"));
            return false;
        }

        itemData.setBoolean("is-sold", true);

        GamePlayerBuyEvent event = new GamePlayerBuyEvent(gameBuyer, item, price);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return false;

        boolean success = attemptToGiveItem(gameBuyer, item);

        if (!success)
            return false;

        game.subMoney(price);

        item.setItemStack(new ItemStack(Material.LIGHT_GRAY_DYE));
        ArmorStand nameStand = getArmorStand(itemData, "name-armor-stand-id");
        ArmorStand priceStand = getArmorStand(itemData, "price-armor-stand-id");
        if (priceStand != null) {
            priceStand.setCustomName(Text.get("shopdisplay.sold"));
        }

        return true;
    }

    private static boolean attemptToGiveItem(IGamePlayer gameBuyer, Item item) {
        if (CollectibleManager.isValidCollectible(item)) {
            DataContainer itemData = new DataContainer(item);
            Collectible collectible = CollectibleManager.getCollectible(itemData.getString("collectible-id"));
            assert collectible != null;

            CollectInfo collectInfo = collectible.giveItem(item, gameBuyer, CollectMethod.SHOP);
            return collectInfo != null;

        } else {
            return gameBuyer.giveItem(item.getItemStack());

        }
    }

    private static ArmorStand getArmorStand(DataContainer data, String id) {
        try {
            Entity entity = Bukkit.getEntity(UUID.fromString(data.getString(id)));
            if (entity instanceof ArmorStand armorStand)
                return armorStand;
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
