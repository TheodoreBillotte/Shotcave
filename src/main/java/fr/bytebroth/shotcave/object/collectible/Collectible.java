package fr.bytebroth.shotcave.object.collectible;

import fr.bytebroth.shotcave.Shotcave;
import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.manager.CollectibleManager;
import fr.bytebroth.shotcave.api.object.IDataContainer;
import fr.bytebroth.shotcave.api.object.collectible.CollectInfo;
import fr.bytebroth.shotcave.api.object.collectible.CollectMethod;
import fr.bytebroth.shotcave.api.object.collectible.ICollectible;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;
import fr.bytebroth.shotcave.manager.EntityManager;
import fr.bytebroth.shotcave.tool.DataContainer;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import fr.bytebroth.shotcave.translation.Text;
import fr.bytebroth.shotcave.ui.FloatingDisplay;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.joml.Vector3d;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Collectible implements ICollectible {
    private static final int OUT_OF_BOUNDS_TELEPORT_DELAY_TICKS = 20;
    private final Material material;
    private final String collectibleId;
    private final Set<CollectMethod> collectMethods;
    private final long collectDelayMillis = 500;

//                          String collectibleId, Material material, CollectMethod collectMethod) {
    protected Collectible(ConfigurationSection config) {
        this.collectibleId = config.getName();
        this.material = Material.valueOf(config.getString("material", "BARRIER").toUpperCase());
//        this.collectMethod = CollectMethod.valueOf(config.getString("collect-method", "INSTANT").toUpperCase());

        Set<CollectMethod> methods = new HashSet<>();
        config.getStringList("collect-methods").forEach(methodName -> {
            LoggerUtil.broadcast("methodName " + methodName);
            methods.add(
                CollectMethod.valueOf(methodName.toUpperCase())
            );
        });
        this.collectMethods = methods;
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

    public IGameEntity spawnItem(IGame game, Location location, int amount) {
        return dropItem(game, location, amount, getItemStack());
    }

    public IGameEntity dropItem(IGame game, Location location, int amount) {
        return dropItem(game, location, amount, true);
    }

    public IGameEntity dropItem(IGame game, Location location, int amount, boolean showNametags) {
        return dropItem(game, location, amount, getItemStack(), showNametags);
    }

    public IGameEntity dropItem(IGame game, Location location, int amount, ItemStack itemStack) {
        return dropItem(game, location, amount, itemStack, true);
    }

    public IGameEntity dropItem(IGame game, Location location, int amount, ItemStack itemStack, boolean showNametags) {
        assert location.getWorld() != null;
        Item item = location.getWorld().dropItem(location, itemStack);
        IGameEntity gameItem = EntityManager.getGameEntityStatic(item, game);

        markItemAsCollectible(gameItem, amount, showNametags);

        Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> {
            Location loc = item.getLocation();
            if (!game.isInBounds(loc))
                item.teleport(location);
        }, OUT_OF_BOUNDS_TELEPORT_DELAY_TICKS);
        return gameItem;
    }

    public void markItemAsCollectible(IGameEntity item, int amount) {
        markItemAsCollectible(item, amount, true);
    }
    public void markItemAsCollectible(IGameEntity item, int amount, boolean showNametags) {
        IDataContainer data = item.getDataContainer();
        Item itemEntity = (Item) item.getEntity();

        data.setString("type", "collectible-entity");
        data.setString("collectible-id", this.collectibleId);
        data.setBoolean("is-shopdisplay", false);
        data.setLong("drop-time-millis", System.currentTimeMillis());
        data.setInt("amount", amount);

        itemEntity.setGlowing(true);
        itemEntity.setInvulnerable(true);

        String droppedName = this.getDroppedName(this.getAmount(itemEntity));
        itemEntity.setCustomName(droppedName);
        itemEntity.setCustomNameVisible(false);

        if (!showNametags)
            return;

        if (droppedName != null) {
            FloatingDisplay.spawnFollowingText(item, new Vector3d(0, .5, 0), "§cAmount", (armorStand) ->
                    armorStand.setCustomName(this.getDroppedName(this.getAmount(itemEntity)))
            );
        }

//        if (!getCollectMethod().isInstant()) {
//            FloatingDisplay.spawnFollowingText(item, new Vector3d(0, .2, 0),
//                Text.get(
//                    switch (getCollectMethod()) {
//                        case SNEAK -> "ui.prompt.collect.sneak";
//                        case RIGHT_CLICK -> "ui.prompt.collect.right-click";
////                        case SNEAK_OR_CLICK -> "ui.prompt.collect.sneak-or-click";
//                        default -> "";
//                    }
//                )
//            );
//        }
    }

    @Override
    public boolean isCollectMethodSneak() {
        return collectMethods.contains(CollectMethod.SNEAK);
    }

    @Override
    public boolean isCollectMethodInstant() {
        return collectMethods.contains(CollectMethod.INSTANT);
    }

    @Override
    public boolean isCollectMethodRightClick() {
        return collectMethods.contains(CollectMethod.RIGHT_CLICK);
    }

    @Override
    public boolean isCollectMethodShop() {
        return collectMethods.contains(CollectMethod.SHOP);
    }

    public int getAmount(Item item) {
        DataContainer data = new DataContainer(item);
        if (!CollectibleManager.isValidCollectible(item)) {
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
    public abstract boolean collect(Item item, IGamePlayer player, CollectMethod method);
    public abstract CollectInfo giveItem(Item item, IGamePlayer player, CollectMethod method);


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

    @Override
    public Set<CollectMethod> getCollectMethods() {
        return collectMethods;
    }


    public void playEffects(Player player, String popupTextId, int collectedAmount, Sound extraPickupSound) {
        Location location = player.getLocation();
        World world = location.getWorld();
        assert world != null;
        world.spawnParticle(Particle.CRIT, location, 10);
        world.playSound(location, Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.0f);
        if (extraPickupSound != null)
            world.playSound(location, extraPickupSound, 1.0f, 1.0f);

        // Spawn floating text
        if (popupTextId != null)
            spawnFloatingText(player, popupTextId, collectedAmount, location);
    }

    public void spawnFloatingText(Player player, String textId, int collectedAmount, Location itemLocation) {
        Vector playerDirection = player.getLocation().getDirection();
        Vector forward = new Vector(playerDirection.getX(), 0, playerDirection.getZ());
        forward.normalize().multiply(1.5);
        FloatingDisplay.spawnFloatingText(itemLocation.clone().add(forward), Text.format(textId, collectedAmount), 0.0, 30);
    }

    public long getCollectDelayMillis() {
        return collectDelayMillis;
    }
}
