package fr.theobosse.shotcave.objects.collectibles;

import fr.theobosse.shotcave.api.manager.DataContainer;
import fr.theobosse.shotcave.api.objects.collectibles.CollectInfo;
import fr.theobosse.shotcave.api.objects.collectibles.CollectMethod;
import fr.theobosse.shotcave.api.objects.collectibles.ICollectible;
import fr.theobosse.shotcave.tools.LoggerUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import org.bukkit.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.joml.Vector3d;

import java.util.HashMap;

public abstract class Collectible implements ICollectible {
    public static final HashMap<String, Collectible> collectibles = new HashMap<>();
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
        collectibles.put("item", new CollectibleItem());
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
            LoggerUtil.warning("Collectible.isValidCollectible: item of type collectible doesn't contain collectible-id property");
            return false;
        }
        if (!Collectible.collectibleExists(itemDataContainer.getString("collectible-id"))) {
            LoggerUtil.warning("Collectible.isValidCollectible: Collectible's collectible-id property is not valid: '" + itemDataContainer.getString("collectible-id") + "'");
            return false;
        }
        return true;
    }

    public static Collectible getCollectible(Item item) {
        DataContainer data = new DataContainer(item);
        if (!data.containsString("type"))  return null;
        if (!data.getString("type").equals("collectible-entity"))  return null;
        if (!data.containsString("collectible-id"))  return null;
        return Collectible.getCollectible(data.getString("collectible-id"));
    }

    public static Collectible getCollectible(String id) {
        if (id == null) {
            LoggerUtil.warning("Collectible.getCollectible: Attempt to get collectible with null id");
            return null;
        }
        if (!collectibles.containsKey(id)) {
            LoggerUtil.warning("Collectible.getCollectible: Attempt to get invalid collectible '" + id + "'");
            return null;
        }
        return collectibles.get(id);
    }

    protected ItemStack getRawItemStack() {
        return new ItemStack(this.material);
    }

    protected ItemStack getRawItemStack(int amount) {
        return new ItemStack(this.material, amount);
    }
    public ItemStack getItemStack() {
        return getRawItemStack();
    }
    public ItemStack getItemStack(int amount) {
        return getRawItemStack(amount);
    }

    public Item spawnItem(Location location, int amount) {
        Item item = dropItem(location, amount, getItemStack());
        item.setVelocity(new Vector(0, 0, 0));
        item.teleport(location);
        return item;
    }

    public Item dropItem(Location location, int amount) {
        return dropItem(location, amount, true);
    }
    public Item dropItem(Location location, int amount, boolean showNametags) {
        return dropItem(location, amount, getItemStack(), showNametags);
    }
    public Item dropItem(Location location, int amount, ItemStack itemStack) {
        return dropItem(location, amount, itemStack, true);
    }
    public Item dropItem(Location location, int amount, ItemStack itemStack, boolean showNametags) {
        assert location.getWorld() != null;
        Item item = location.getWorld().dropItem(location, itemStack);

        item.teleport(location.clone().add(0.5, 0.5, 0.5));
        markItemAsCollectible(item, amount, showNametags);
        return item;
    }

    public void markItemAsCollectible(Item item, int amount) {
        markItemAsCollectible(item, amount, true);
    }
    public void markItemAsCollectible(Item item, int amount, boolean showNametags) {
        DataContainer data = new DataContainer(item);

        data.setString("type", "collectible-entity");
        data.setString("collectible-id", this.collectibleId);
        data.setBoolean("is-shopdisplay", false);
        data.setInt("amount", amount);

        item.setGlowing(true);
        item.setInvulnerable(true);

        String droppedName = this.getDroppedName(this.getAmount(item));
        item.setCustomName(droppedName);
        item.setCustomNameVisible(false);

        if (!showNametags)
            return;

        if (droppedName != null) {
            DisplayText.spawnFollowingText(item, new Vector3d(0, .5, 0), "§cAmount", (armorStand) ->
                    armorStand.setCustomName(this.getDroppedName(this.getAmount(item)))
            );
        }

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
    }

    public int getAmount(Item item) {
        DataContainer data = new DataContainer(item);
        if (!Collectible.isValidCollectible(item)) {
            LoggerUtil.warning("Collectible.getAmount: attempt to get amount of non-collectible");
            return -1;
        }
        return data.getInt("amount") * item.getItemStack().getAmount();
    }

    /**
     * Returns the string representing the floating text above the dropped item.
     *
     * @param amount The amount stored in the item.
     * @return The string that should be displayed above the item.
     */
    public abstract String getDroppedName(int amount);
    public abstract boolean collect(Item item, Player player);
    public abstract CollectInfo giveItem(Item item, Player player);


    /**
     * Manages the pickup of a collectible itemStack. Correctly returns the amount that should be given to the
     * collector. (Correctly manages cases where the ItemStack size and amount per item are more than 1)
     *
     * @param item               The collectible that is being picked up
     * @param collectorAmount    The amount of the Collectible's resource (ammo, health...) that the collector (player, ...) has
     * @param collectorMaxAmount The maximum amount the collector can have
     * @return The amount that should be given the collector
     */
    public int getPickupAmount(Item item, int collectorAmount, int collectorMaxAmount) {
        // TODO: unit tests
        DataContainer itemDataContainer = new DataContainer(item);

        int stackSize = item.getItemStack().getAmount();
        if (stackSize == 0) {
            LoggerUtil.warning("Collectible.pickupItem: attempt to collect item with stack size 0");
            return 0;
        }
        int amountPerItem = itemDataContainer.getInt("amount");
        int totalItemAmount = amountPerItem * stackSize;

        int collectorMissingAmount = collectorMaxAmount - collectorAmount;

        // Add just the right amount of ammo
        if (collectorMissingAmount <= 0)
            return 0;

        // If the item has less to offer than what the collector is missing, let them collect everything
        // If the item has more to offer than what the collector is missing, only give them what is needed
        return Math.min(collectorMissingAmount, totalItemAmount);
    }

    public int getTotalItemAmount(Item item) {
        DataContainer itemDataContainer = new DataContainer(item);
        int amountPerItem = itemDataContainer.getInt("amount");
        return amountPerItem * item.getItemStack().getAmount();
    }

    public String getCollectibleId() {
        return collectibleId;
    }

    public CollectMethod getCollectMethod() {
        return collectMethod;
    }



      /////////////////////////////
     //     STATIC METHODS      //
    /////////////////////////////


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
    }

}
