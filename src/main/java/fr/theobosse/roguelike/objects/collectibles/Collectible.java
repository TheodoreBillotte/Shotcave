package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import org.joml.Vector3d;

import java.util.HashMap;
import java.util.List;

public abstract class Collectible {
    private final Material material;
    private final String collectibleId;

    public static HashMap<String, Collectible> collectibles = new HashMap<>();

    protected Collectible(String collectibleId, Material material) {
        this.collectibleId = collectibleId;
        this.material = material;
    }

    public static void load() {
        collectibles.put("ammo", new Ammo());
        collectibles.put("health", new Health());
    }

    public static boolean collectibleExists(String collectibleId) {
        if (collectibleId == null)
            return false;
        return collectibles.containsKey(collectibleId);
    }

    public static boolean isValidCollectible(ItemStack itemStack, String collectibleId) {
        if (isValidCollectible(itemStack))
            return true;
        DataManager itemDataManager = new DataManager(itemStack);
        return itemDataManager.getString("collectible-id").equals(collectibleId);
    }

    public static boolean isValidCollectible(ItemStack itemStack) {
        DataManager itemDataManager = new DataManager(itemStack);
        if (! itemDataManager.containsString("type")) {
            return false;
        }
        if (! itemDataManager.getString("type").equals("collectible")) {
            return false;
        }
        if (! itemDataManager.containsString("collectible-id")) {
            DebugUtil.warning("Collectible.isValidCollectible: item of type collectible doesn't contain collectible-id property");
            return false;
        }
        if (! Collectible.collectibleExists(itemDataManager.getString("collectible-id"))) {
            DebugUtil.warning("Collectible.isValidCollectible: Collectible's collectible-id property is not valid: '"+ itemDataManager.getString("collectible-id") + "'");
            return false;
        }
        return true;
    }

    public static Collectible getCollectible(String id) {
        if (id == null) {
            DebugUtil.warning("Collectible.getCollectible: Attempt to get collectible with null id");
            return null;
        }
        if (!collectibles.containsKey(id)) {
            DebugUtil.warning("Collectible.getCollectible: Attempt to get invalid collectible '" + id + "'");
            return null;
        }
        return collectibles.get(id);
    }

    public ItemStack getItem(int amount) {
        ItemStack itemStack = new ItemStack(this.material);
        ItemMeta itemMeta = itemStack.getItemMeta();
        DataManager dataManager = new DataManager(itemStack);

        // CUSTOMIZE AMMO
        // FIXME: this doesn't work
        assert itemMeta != null;
        itemMeta.setDisplayName("§5Munitions §e(§a§l" + amount + "§e)");
        itemMeta.setLore(List.of("Permet de recharger les armes."));
        itemStack.setItemMeta(itemMeta);

        dataManager.setString("type", "collectible");
        dataManager.setString("collectible-id", this.collectibleId);
        dataManager.setInt("amount", amount);

        return itemStack;
    }

    public void spawnItem(Location location, int amount) {
        Item item = dropItem(location, amount);
        item.setVelocity(new Vector(0, 0, 0));
        item.teleport(location);
    }

    public Item dropItem(Location location, int amount) {
        assert location.getWorld() != null;
        Item item = location.getWorld().dropItem(location, getItem(amount));
//        item.setGlowing(true);
        DisplayText.spawnFollowingText(item, new Vector3d(0, .5, 0), "§cAmount", (armorStand) ->
                armorStand.setCustomName(String.format("§6" + amount + "§l ⛄", amount)));
        return item;
    }

    public static ItemStack getAmmoItem(int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").getItem(amount);
    }
    public static void spawnAmmoItem(Location location, int amount) {
        assert collectibles.containsKey("ammo");
        collectibles.get("ammo").spawnItem(location, amount);
    }
    public static void dropAmmoItem(Location location, int amount) {
        assert collectibles.containsKey("ammo");
        collectibles.get("ammo").dropItem(location, amount);
    }
    public static ItemStack getHealthItem(int amount) {
        assert collectibles.containsKey("health");
        return collectibles.get("health").getItem(amount);
    }
    public static void spawnHealthItem(Location location, int amount) {
        assert collectibles.containsKey("health");
        collectibles.get("health").spawnItem(location, amount);
    }
    public static void dropHealthItem(Location location, int amount) {
        assert collectibles.containsKey("health");
        collectibles.get("health").dropItem(location, amount);
    }

    public abstract void onPickup(EntityPickupItemEvent event);

    public String getCollectibleId() {
        return collectibleId;
    }
}
