package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.objects.collectibles.*;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.HashMap;

public class CollectibleManager {
    public static final HashMap<String, Collectible> collectibles = new HashMap<>();

    public static void load() {
        collectibles.clear();
        collectibles.put("item", new CollectibleItem());
        collectibles.put("ammo", new Ammo());
        collectibles.put("health", new Health());
        collectibles.put("money", new Money());
        collectibles.put("key", new Key());
        collectibles.put("armor", new ArmorCollectible());
    }

    public static boolean collectibleExists(String collectibleId) {
        if (collectibleId == null)
            return false;
        return collectibles.containsKey(collectibleId);
    }

    public static boolean isValidCollectible(Item item, String collectibleId) {
        if (isValidCollectible(item))
            return true;
        DataContainer itemDataContainer = new DataContainer(item);
        return itemDataContainer.getString("collectible-id").equals(collectibleId);
    }

    public static boolean isValidCollectible(Item item) {
        if (item == null) return false;

        DataContainer itemDataContainer = new DataContainer(item);
        if (!itemDataContainer.containsString("type")) return false;
        if (!itemDataContainer.getString("type").equals("collectible-entity")) return false;
        if (!itemDataContainer.containsString("collectible-id")) {
            LoggerUtil.warning("CollectibleManager.isValidCollectible: item of type collectible doesn't contain collectible-id property");
            return false;
        }
        if (!collectibleExists(itemDataContainer.getString("collectible-id"))) {
            LoggerUtil.warning("CollectibleManager.isValidCollectible: Collectible's collectible-id property is not valid: '" + itemDataContainer.getString("collectible-id") + "'");
            return false;
        }
        return true;
    }

    public static Collectible getCollectible(Item item) {
        DataContainer data = new DataContainer(item);
        if (!data.containsString("type"))  return null;
        if (!data.getString("type").equals("collectible-entity"))  return null;
        if (!data.containsString("collectible-id"))  return null;
        return getCollectible(data.getString("collectible-id"));
    }

    public static Collectible getCollectible(String id) {
        if (id == null) {
            LoggerUtil.warning("CollectibleManager.getCollectible: Attempt to get collectible with null id");
            return null;
        }
        if (!collectibles.containsKey(id)) {
            LoggerUtil.warning("CollectibleManager.getCollectible: Attempt to get invalid collectible '" + id + "'");
            return null;
        }
        return collectibles.get(id);
    }


    public static ItemStack getAmmoItem() {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").getItemStack();
    }

    public static Item spawnAmmoItem(Location location, int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").spawnItem(location, amount);
    }

    public static Item dropAmmoItem(Location location, int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").dropItem(location, amount);
    }

    public static ItemStack getHealthItem() {
        assert collectibles.containsKey("health");
        return collectibles.get("health").getItemStack();
    }

    public static Item spawnHealthItem(Location location, int amount) {
        assert collectibles.containsKey("health");
        return collectibles.get("health").spawnItem(location, amount);
    }

    public static Item dropHealthItem(Location location, int amount) {
        assert collectibles.containsKey("health");
        return collectibles.get("health").dropItem(location, amount);
    }

    public static ItemStack getMoneyItem(int amount) {
        assert collectibles.containsKey("money");
        return collectibles.get("money").getItemStack(amount);
    }

    public static Item spawnMoneyItem(Location location, int amount) {
        assert collectibles.containsKey("money");
        return collectibles.get("money").spawnItem(location, amount);
    }

    public static Item dropMoneyItem(Location location, int amount) {
        assert collectibles.containsKey("money");
        return collectibles.get("money").dropItem(location, amount);
    }

    public static ItemStack getKeyItem(int amount) {
        assert collectibles.containsKey("key");
        return collectibles.get("key").getItemStack(amount);
    }

    public static Item dropKeyItem(Location location, int amount) {
        assert collectibles.containsKey("key");
        return collectibles.get("key").dropItem(location, amount);
    }

    public static ItemStack getCollectibleItem(ItemStack itemStack) {
        assert collectibles.containsKey("item");
        return collectibles.get("item").getItemStack();
    }

    public static Item dropCollectibleItem(Location location, ItemStack itemStack, boolean showNameTags) {
        assert collectibles.containsKey("item");
        return collectibles.get("item").dropItem(location, 1, itemStack, showNameTags);
    }


    public static ItemStack getKeyItemItem(int amount) {
        assert collectibles.containsKey("armor");
        return collectibles.get("armor").getItemStack(amount);
    }
    public static Item dropArmorItem(Location location, ItemStack itemStack, boolean showNameTags) {
        assert collectibles.containsKey("armor");
        return collectibles.get("armor").dropItem(location, 1, itemStack, showNameTags);
    }
}
