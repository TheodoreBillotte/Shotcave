package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.GameEntity;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameUtil;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import net.minecraft.nbt.StringTag;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.UUID;

public class ShopDisplay extends GameEntity {

    public ShopDisplay() {
    }

    public static Entity spawn(Location loc, Game game, ItemStack itemStack, int price) {
        World world = loc.getWorld();
        assert world != null;
        Item item = world.spawn(loc, Item.class, (e) -> {
            e.setItemStack(itemStack);
            e.setPickupDelay(3000000); //TODO: use events
        });
        item.setVelocity(new Vector(0, 0, 0));

        ArmorStand armorStand = DisplayText.spawnFollowingText(item, new Vector3d(0, 0.3, 0), Text.format("money.label", price));

        DataManager itemData = new DataManager(item);
        itemData.setString("type", "shopdisplay");
        itemData.setBoolean("is-sold", false);
        itemData.setString("armor-stand-id", armorStand.getUniqueId().toString());

        return armorStand;
    }

    public static boolean isShopDisplay(@Nullable Entity entity) {
        // TODO: move this to GameEntity
        if (entity == null)
            return false;
        DataManager data = new DataManager(entity);
        return data.containsString("type") && data.getString("type").equals("shopdisplay");
    }

    public static boolean onBuy(Item item, Player buyer) {
        DataManager data = new DataManager(item);
        if (data.getBoolean("is-sold"))
            return false;

        data.setBoolean("is-sold", true);

        ItemStack itemStack = item.getItemStack();

        if (Collectible.isValidCollectible(itemStack)) {
            DataManager itemData = new DataManager(itemStack);
            Collectible collectible = Collectible.getCollectible(itemData.getString("collectible-id"));
            assert collectible != null;

            collectible.giveItem(itemStack, buyer.getPlayer());

        } else {
            buyer.getInventory().addItem(item.getItemStack());
            item.setItemStack(new ItemStack(Material.LIGHT_GRAY_DYE));

        }

        ArmorStand armorStand = getArmorStand(data);
        if (armorStand != null) {
            armorStand.setCustomName(Text.get("shopdisplay.sold"));
        }

        return true;
    }

    private static ArmorStand getArmorStand(DataManager data) {
        try {
            Entity entity = Bukkit.getEntity(UUID.fromString(data.getString("armor-stand-id")));
            if (entity instanceof ArmorStand armorStand)
                return armorStand;
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
