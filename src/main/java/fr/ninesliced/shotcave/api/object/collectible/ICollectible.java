package fr.ninesliced.shotcave.api.object.collectible;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public interface ICollectible {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    Set<CollectMethod> getCollectMethods();

    ItemStack getItemStack(int amount);
    ItemStack getItemStack();


    /**
     * Returns the string representing the floating text above the dropped item.
     *
     * @param amount The amount stored in the item.
     * @return The string that should be displayed above the item.
     */
    String getDroppedName(int amount);
    String getCollectibleId();


    /**
     * Manages the pickup of a collectible itemStack. Correctly returns the amount that should be given to the
     * collector. (Correctly manages cases where the ItemStack size and amount per item are more than 1)
     *
     * @param item               The collectible that is being picked up
     * @param collectorAmount    The amount of the Collectible's resource (ammo, health...) that the collector (player, ...) has
     * @param collectorMaxAmount The maximum amount the collector can have
     * @return The amount that should be given the collector
     */
    int getPickupAmount(Item item, int collectorAmount, int collectorMaxAmount);
    int getTotalItemAmount(Item item);

    boolean isCollectMethodSneak();

    boolean isCollectMethodInstant();

    boolean isCollectMethodRightClick();

    boolean isCollectMethodShop();

    int getAmount(Item item);


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    boolean collect(Item item, IGamePlayer player, CollectMethod method);
    CollectInfo giveItem(Item item, IGamePlayer player, CollectMethod method);

    IGameEntity dropItem(IGame game, Location location, int amount);
    IGameEntity dropItem(IGame game, Location location, int amount, boolean showNametags);
    IGameEntity dropItem(IGame game, Location location, int amount, ItemStack itemStack);
    IGameEntity dropItem(IGame game, Location location, int amount, ItemStack itemStack, boolean showNametags);

    IGameEntity spawnItem(IGame game, Location location, int amount);

    void markItemAsCollectible(IGameEntity item, int amount);
    void markItemAsCollectible(IGameEntity item, int amount, boolean showNametags);

}
