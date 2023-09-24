package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.loot.LootTableManager;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.collectibles.CollectInfo;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
import net.minecraft.world.item.Items;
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

    public static Entity spawn(Location loc, LootTableManager lootTable, int price) {
        World world = loc.getWorld();
        assert world != null;

        Location bufferLoc = new Location(loc.getWorld(), 0, 30000, 0);
        ArrayList<Item> items = lootTable.dropRandomItems(bufferLoc, false);
        Item item;
        if (items.size() == 0) {
            item = world.dropItem(bufferLoc, new ItemStack(Material.BARRIER));
            DebugUtil.warning("ShopDisplay.spawn: the loot table '" + lootTable.getName() + "' dropped nothing, defaulting to a barrier item");
        } else {
            item = items.get(0);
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

        // PINNN
        // TODO: name armor stand
//        ItemMeta itemMeta = item.getItemStack().getItemMeta();
//        String itemName = (itemMeta != null && itemMeta.hasDisplayName()) ? itemMeta.getDisplayName() : "item";
        String itemName = item.getCustomName();
        DataManager itemData = new DataManager(item);
        if (Collectible.isValidCollectible(item)) {
            Collectible collectible = Collectible.getCollectible(itemData.getString("collectible-id"));
            assert collectible != null;
            itemName = collectible.getDroppedName(itemData.getInt("amount"));
        }

        ArmorStand nameText = DisplayText.spawnFollowingText(item, new Vector3d(0, 0.65, 0), itemName);
        ArmorStand priceText = DisplayText.spawnFollowingText(item, new Vector3d(0, 0.4, 0), Text.format("money.label", price));

        itemData.setBoolean("is-shopdisplay", true);
        itemData.setBoolean("is-sold", false);
        itemData.setInt("price", price);
        itemData.setString("name-armor-stand-id", nameText.getUniqueId().toString());
        itemData.setString("price-armor-stand-id", priceText.getUniqueId().toString());
        return item;
    }

    public static boolean isShopDisplay(@Nullable Entity entity) {
        // TODO: move this to GameEntity
        if (entity == null)
            return false;
        DataManager data = new DataManager(entity);
        return data.containsString("type") && data.getBoolean("is-shopdisplay");
    }

    public static boolean buy(Item item, Player buyer) {
        DataManager itemData = new DataManager(item);
        if (itemData.getBoolean("is-sold"))
            return false;

        int price = itemData.getInt("price");
        GamePlayer gameBuyer = GameManager.getGamePlayer(buyer);
        Game game = gameBuyer.getGame();
        if (game == null) {
            UIManager.newNotification(buyer, Text.get("command.game.not-in-game"));
            return false;
        }
        if (!gameBuyer.isAlive())
            return false;
        if (game.getMoney() < price)
            return false;

        itemData.setBoolean("is-sold", true);

        ItemStack itemStack = item.getItemStack();
        boolean success = attemptToGiveItem(gameBuyer, item);

        if (success) {
            game.subMoney(price);

            item.setItemStack(new ItemStack(Material.LIGHT_GRAY_DYE));
            ArmorStand nameStand = getArmorStand(itemData, "name-armor-stand-id");
            ArmorStand priceStand = getArmorStand(itemData, "price-armor-stand-id");
            if (priceStand != null) {
                priceStand.setCustomName(Text.get("shopdisplay.sold"));
            }

            return true;
        }
        return false;
    }

    private static boolean attemptToGiveItem(GamePlayer gameBuyer, Item item) {
        Player buyer = gameBuyer.getPlayer().getPlayer();
        if (buyer == null)
            return false;

        if (Collectible.isValidCollectible(item)) {
            DataManager itemData = new DataManager(item);
            Collectible collectible = Collectible.getCollectible(itemData.getString("collectible-id"));
            assert collectible != null;

            CollectInfo collectInfo = collectible.giveItem(item, buyer);
            return collectInfo != null;

        } else {
            return gameBuyer.giveItem(item.getItemStack());

        }
    }

    private static ArmorStand getArmorStand(DataManager data, String id) {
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
