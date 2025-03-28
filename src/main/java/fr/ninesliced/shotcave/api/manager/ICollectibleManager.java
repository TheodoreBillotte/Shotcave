package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.collectible.Collectible;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

public interface ICollectibleManager {
    void load();
    boolean collectibleExists(String collectibleId);
    boolean isValidCollectible(Item item, String collectibleId);
    boolean isValidCollectible(Item item);
    Collectible getCollectible(Item item);
    Collectible getCollectible(String id);
    ItemStack getAmmoItem();
    IGameEntity spawnAmmoItem(IGame game, Location location, int amount);
    IGameEntity dropAmmoItem(IGame game, Location location, int amount);
    ItemStack getHealthItem();
    IGameEntity spawnHealthItem(IGame game, Location location, int amount);
    IGameEntity dropHealthItem(IGame game, Location location, int amount);
    ItemStack getMoneyItem(int amount);
    IGameEntity spawnMoneyItem(IGame game, Location location, int amount);
    IGameEntity dropMoneyItem(IGame game, Location location, int amount);
    ItemStack getKeyItem(int amount);
    IGameEntity dropKeyItem(IGame game, Location location, int amount);
    ItemStack getCollectibleItem(ItemStack itemStack);
    IGameEntity dropCollectibleItem(IGame game, Location location, ItemStack itemStack, boolean showNameTags);
    ItemStack getArmorItem(int amount);
    IGameEntity dropArmorItem(IGame game, Location location, ItemStack itemStack, boolean showNameTags);
}