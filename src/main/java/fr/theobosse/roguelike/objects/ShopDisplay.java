package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.collectibles.CollectInfo;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import fr.theobosse.roguelike.ui.UIManager;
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

import java.util.UUID;

public class ShopDisplay {

    public ShopDisplay() {
    }

    public static Entity spawn(Location loc, ItemStack itemStack, int price) {
        World world = loc.getWorld();
        assert world != null;
        Item item = world.spawn(loc, Item.class, (e) -> {
            e.setItemStack(itemStack);
            e.setPickupDelay(3000000); //TODO: use events
        });
        item.setVelocity(new Vector(0, 0, 0));

        // TODO: name armor stand
        ItemMeta itemMeta = itemStack.getItemMeta();
        String itemName = itemMeta == null ? "item" : itemMeta.getDisplayName();
        if (Collectible.isValidCollectible(itemStack)) {
            DataManager itemData = new DataManager(itemStack);
            Collectible collectible = Collectible.getCollectible(itemData.getString("collectible-id"));
            assert collectible != null;
            itemName = collectible.getDroppedName(itemData.getInt("amount"));
        }

        ArmorStand nameText = DisplayText.spawnFollowingText(item, new Vector3d(0, 0.65, 0), itemName);
        ArmorStand priceText = DisplayText.spawnFollowingText(item, new Vector3d(0, 0.4, 0), Text.format("money.label", price));

        DataManager itemData = new DataManager(item);
        itemData.setString("type", "shopdisplay");
        itemData.setBoolean("is-sold", false);
        itemData.setInt("price", price);
        itemData.setString("name-armor-stand-id", nameText.getUniqueId().toString());
        itemData.setString("price-armor-stand-id", priceText.getUniqueId().toString());

//        BlockDisplay display = loc.getWorld().spawn(loc, BlockDisplay.class);
//        display.setBlock(Bukkit.createBlockData(Material.COMPOSTER));
//        display.setRotation(23, 23);

        return priceText;
    }

    public static boolean isShopDisplay(@Nullable Entity entity) {
        // TODO: move this to GameEntity
        if (entity == null)
            return false;
        DataManager data = new DataManager(entity);
        return data.containsString("type") && data.getString("type").equals("shopdisplay");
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
        if (game.getMoney() < price)
            return false;

        itemData.setBoolean("is-sold", true);

        ItemStack itemStack = item.getItemStack();
        boolean success = attemptToGiveItem(gameBuyer, itemStack);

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

    private static boolean attemptToGiveItem(GamePlayer gameBuyer, ItemStack itemStack) {
        Player buyer = gameBuyer.getPlayer().getPlayer();
        if (buyer == null)
            return false;

        if (Collectible.isValidCollectible(itemStack)) {
            DataManager itemData = new DataManager(itemStack);
            Collectible collectible = Collectible.getCollectible(itemData.getString("collectible-id"));
            assert collectible != null;

            CollectInfo collectInfo = collectible.giveItem(itemStack, buyer);
            return collectInfo != null;

        } else if (Weapon.isWeapon(itemStack)) {
            return gameBuyer.giveWeapon(itemStack);

        } else {
            buyer.getInventory().addItem(itemStack);
            return true;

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
