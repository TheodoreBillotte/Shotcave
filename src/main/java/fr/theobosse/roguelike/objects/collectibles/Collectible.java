package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Debug;
import org.joml.Vector3d;

import javax.xml.crypto.Data;
import java.util.HashMap;
import java.util.List;

public abstract class Collectible {
    public static HashMap<String, Collectible> collectibles = new HashMap<>();
    private final Material material;
    private final String collectibleId;
    private final boolean sneakToCollect;

    protected Collectible(String collectibleId, Material material, boolean sneakToCollect) {
        this.collectibleId = collectibleId;
        this.material = material;
        this.sneakToCollect = sneakToCollect;
    }

    protected Collectible(String collectibleId, Material material) {
        this(collectibleId, material, false);
    }

    public static void load() {
        collectibles.clear();
        collectibles.put("ammo", new Ammo());
        collectibles.put("health", new Health());
        collectibles.put("money", new Money());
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
        if (!itemDataManager.containsString("type")) {
            return false;
        }
        if (!itemDataManager.getString("type").equals("collectible")) {
            return false;
        }
        if (!itemDataManager.containsString("collectible-id")) {
            DebugUtil.warning("Collectible.isValidCollectible: item of type collectible doesn't contain collectible-id property");
            return false;
        }
        if (!Collectible.collectibleExists(itemDataManager.getString("collectible-id"))) {
            DebugUtil.warning("Collectible.isValidCollectible: Collectible's collectible-id property is not valid: '" + itemDataManager.getString("collectible-id") + "'");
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

    public static ItemStack getMoneyItem(int amount) {
        assert collectibles.containsKey("money");
        return collectibles.get("money").getItem(amount);
    }

    public static void spawnMoneyItem(Location location, int amount) {
        assert collectibles.containsKey("money");
        collectibles.get("money").spawnItem(location, amount);
    }

    public static void dropMoneyItem(Location location, int amount) {
        assert collectibles.containsKey("money");
        collectibles.get("money").dropItem(location, amount);
    }

    public static ItemStack getKeyItem(int amount) {
        assert collectibles.containsKey("key");
        return collectibles.get("money").getItem(amount);
    }

    public static void dropKeyItem(Location location, int amount) {
        assert collectibles.containsKey("key");
        collectibles.get("key").dropItem(location, amount);
    }

    public ItemStack getItem(int amount) {
        ItemStack itemStack = getItemStack();
        ItemMeta itemMeta = itemStack.getItemMeta();
        DataManager dataManager = new DataManager(itemStack);

        // CUSTOMIZE AMMO
        // FIXME: this doesn't work
        assert itemMeta != null;
        itemMeta.setDisplayName("§5Ammo §e(§a§l" + amount + "§e)");
        itemMeta.setLore(List.of("Charges weapons."));
        itemStack.setItemMeta(itemMeta);

        dataManager.setString("type", "collectible");
        dataManager.setString("collectible-id", this.collectibleId);
        dataManager.setInt("amount", amount);

        return itemStack;
    }

    public ItemStack getItemStack() {
        return new ItemStack(this.material);
    }

    public void spawnItem(Location location, int amount) {
        Item item = dropItem(location, amount);
        item.setVelocity(new Vector(0, 0, 0));
        item.teleport(location);
    }

    public Item dropItem(Location location, int amount) {
        assert location.getWorld() != null;
        Item item = location.getWorld().dropItem(location, getItem(amount));
        item.setGlowing(true);
        item.teleport(location.clone().add(0.5, 0.5, 0.5));
        DisplayText.spawnFollowingText(item, new Vector3d(0, .5, 0), "§cAmount", (armorStand) ->
                armorStand.setCustomName(this.getDroppedName(this.getAmount(item)))
        );

        if (isSneakToCollect())
            DisplayText.spawnFollowingText(item, new Vector3d(0, .2, 0), Text.format("ui.prompt-sneak-collect"));
        return item;
    }

    public int getAmount(Item item) {
        return getAmount(item.getItemStack());
    }
    public int getAmount(ItemStack itemStack) {
        DataManager data = new DataManager(itemStack);
        if (!Collectible.isValidCollectible(itemStack)) {
            DebugUtil.warning("Collectible.getAmount: attempt to get amount of non-collectible");
            return -1;
        }
        return data.getInt("amount") * itemStack.getAmount();
    }

    /**
     * Returns the string representing the floating text above the dropped item.
     *
     * @param amount The amount stored in the item.
     * @return The string that should be displayed above the item.
     */
    public abstract String getDroppedName(int amount);

    /**
     * Manages the pickup of a collectible itemStack. Correctly subtracts the amount that should be taken from the
     * ItemStack, deletes the item or spawns a new one if needed, and returns the amount that should be given to the
     * collector. (Correctly manages cases where the ItemStack size and amount per item are more than 1)
     *
     * @param item               The item of Collectibles that is being picked up
     * @param collectorAmount    The amount of the Collectible's resource (ammo, health...) that the collector (player, ...) has
     * @param collectorMaxAmount The maximum amount the collector can have
     * @return The amount that should be given the collector
     */
    public int pickupItem(Item item, int collectorAmount, int collectorMaxAmount) {
        ItemStack itemStack = item.getItemStack();
        DataManager itemDataManager = new DataManager(itemStack);

        int stackSize = itemStack.getAmount();
        if (stackSize == 0) {
            DebugUtil.warning("Collectible.pickupItem: attempt to collect item with stack size 0");
            return 0;
        }
        int amountPerItem = itemDataManager.getInt("amount");
        int totalItemAmount = amountPerItem * stackSize;

        int collectorMissingAmount = collectorMaxAmount - collectorAmount;

        // Add just the right amount of ammo
        if (collectorMissingAmount <= 0)
            return 0;
        if (collectorMissingAmount >= totalItemAmount) {
            // If the item has less to offer than what the collector is missing, let them collect everything
            item.remove();
            return totalItemAmount;
        } else {
            // If the item has more to offer than what the collector is missing, only give them what is needed

            int amountAfterCollect = totalItemAmount - collectorMissingAmount;
            // Manage cases where there are more than 1 item in the itemStack
            /*if (stackSize == 1) {
                itemDataManager.setInt("amount", amountAfterCollect);
            } else {
            }*/
            item.remove();
            this.spawnItem(item.getLocation(), amountAfterCollect);

            return collectorMissingAmount;
        }
    }

    public void spawnFloatingText(Player player, String textId, int collectedAmount, Location itemLocation) {
        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);
        DisplayText.spawnFloatingText(itemLocation.clone().add(forward), Text.format(textId, collectedAmount), 0.0, 30);
    } //

    public abstract void onPickup(EntityPickupItemEvent event);

    public String getCollectibleId() {
        return collectibleId;
    }

    public boolean isSneakToCollect() {
        return sneakToCollect;
    }
}
