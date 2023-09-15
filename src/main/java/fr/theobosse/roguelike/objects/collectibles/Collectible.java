package fr.theobosse.roguelike.objects.collectibles;

import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.DisplayText;
import org.bukkit.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.joml.Vector3d;

import java.util.HashMap;

public abstract class Collectible {
    public static HashMap<String, Collectible> collectibles = new HashMap<>();
    private final Material material;
    private final String collectibleId;
    private final CollectMethod collectMethod;

    protected Collectible(String collectibleId, Material material, CollectMethod collectMethod) {
        this.collectibleId = collectibleId;
        this.material = material;
        this.collectMethod = collectMethod;
    }

    protected Collectible(String collectibleId, Material material) {
        this(collectibleId, material, CollectMethod.INSTANT);
    }

    public static void load() {
        collectibles.clear();
        collectibles.put("ammo", new Ammo());
        collectibles.put("health", new Health());
        collectibles.put("money", new Money());
        collectibles.put("key", new Key());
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
        if (itemStack == null) return false;

        DataManager itemDataManager = new DataManager(itemStack);
        if (!itemDataManager.containsString("type")) return false;
        if (!itemDataManager.getString("type").equals("collectible")) return false;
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

    public static Collectible getCollectible(Item item) {
        DataManager data = new DataManager(item);
        if (!data.containsString("type"))  return null;
        if (!data.getString("type").equals("collectible-entity"))  return null;
        return Collectible.getCollectible(item.getItemStack());
    }

    public static Collectible getCollectible(ItemStack itemStack) {
        DataManager data = new DataManager(itemStack);
        if (!data.getString("type").equals("collectible"))  return null;
        if (!data.containsString("collectible-id"))  return null;
        return Collectible.getCollectible(data.getString("collectible-id"));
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
        ItemStack itemStack = getItemStack();
        ItemMeta itemMeta = itemStack.getItemMeta();
        DataManager dataManager = new DataManager(itemStack);

        dataManager.setString("type", "collectible");
        dataManager.setString("collectible-id", this.collectibleId);
        dataManager.setInt("amount", amount);

        return itemStack;
    }

    public ItemStack getItemStack() {
        return new ItemStack(this.material);
    }

    public Item spawnItem(Location location, int amount) {
        Item item = dropItem(location, amount);
        item.setVelocity(new Vector(0, 0, 0));
        item.teleport(location);
        return item;
    }

    public Item dropItem(Location location, int amount) {
        assert location.getWorld() != null;
        Item item = location.getWorld().dropItem(location, getItem(amount));
        DataManager data = new DataManager(item);
        data.setString("type", "collectible-entity");

        item.setGlowing(true);
        item.teleport(location.clone().add(0.5, 0.5, 0.5));
        DisplayText.spawnFollowingText(item, new Vector3d(0, .5, 0), "§cAmount", (armorStand) ->
                armorStand.setCustomName(this.getDroppedName(this.getAmount(item)))
        );

        if (getCollectMethod() != CollectMethod.INSTANT) {
            DisplayText.spawnFollowingText(item, new Vector3d(0, .2, 0),
                Text.get(
                    switch (getCollectMethod()) {
                        case SNEAK -> "ui.prompt-sneak-collect";
                        case RIGHT_CLICK -> "ui.prompt-right-click-collect";
                        default -> "";
                    }
                )
            );
        }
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
     * Manages the pickup of a collectible itemStack. Correctly returns the amount that should be given to the
     * collector. (Correctly manages cases where the ItemStack size and amount per item are more than 1)
     *
     * @param itemStack          The itemStack of Collectibles that is being picked up
     * @param collectorAmount    The amount of the Collectible's resource (ammo, health...) that the collector (player, ...) has
     * @param collectorMaxAmount The maximum amount the collector can have
     * @return The amount that should be given the collector
     */
    public int getPickupAmount(ItemStack itemStack, int collectorAmount, int collectorMaxAmount) {
        // TODO: unit tests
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
            return totalItemAmount;
        } else {
            // If the item has more to offer than what the collector is missing, only give them what is needed
            int amountAfterCollect = totalItemAmount - collectorMissingAmount;

            return collectorMissingAmount;
        }
    }

    public int getTotalItemAmount(ItemStack itemStack) {
        DataManager itemDataManager = new DataManager(itemStack);
        int amountPerItem = itemDataManager.getInt("amount");
        return amountPerItem * itemStack.getAmount();
    }


    public static void playEffects(Player player, String popupTextId, int collectedAmount, Sound extraPickupSound) {
        Location location = player.getLocation();
        World world = location.getWorld();
        assert world != null;
        world.spawnParticle(Particle.CRIT, location, 10);
        world.playSound(location, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        world.playSound(location, extraPickupSound, 1.0f, 1.0f);

        // Spawn floating text
        spawnFloatingText(player, popupTextId, collectedAmount, location);
    }

    public static void spawnFloatingText(Player player, String textId, int collectedAmount, Location itemLocation) {
        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);
        DisplayText.spawnFloatingText(itemLocation.clone().add(forward), Text.format(textId, collectedAmount), 0.0, 30);
    } //

    public abstract void onPickup(Item item, Player player);
    public abstract CollectInfo giveItem(ItemStack itemStack, Player player);

    public String getCollectibleId() {
        return collectibleId;
    }

    public CollectMethod getCollectMethod() {
        return collectMethod;
    }

    /*************************************/


    public static ItemStack getAmmoItem(int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").getItem(amount);
    }

    public static Item spawnAmmoItem(Location location, int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").spawnItem(location, amount);
    }

    public static Item dropAmmoItem(Location location, int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").dropItem(location, amount);
    }

    public static ItemStack getHealthItem(int amount) {
        assert collectibles.containsKey("health");
        return collectibles.get("health").getItem(amount);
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
        return collectibles.get("money").getItem(amount);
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
        return collectibles.get("key").getItem(amount);
    }

    public static Item dropKeyItem(Location location, int amount) {
        assert collectibles.containsKey("key");
        return collectibles.get("key").dropItem(location, amount);
    }

}
