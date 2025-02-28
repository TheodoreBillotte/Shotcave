package fr.ninesliced.shotcave.api.manager;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.collectible.*;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

public class CollectibleManager {
    public static final HashMap<String, Collectible> collectibles = new HashMap<>();

    public static void load() {
        LoggerUtil.info("loading collectibles...");
        YamlConfiguration config = Configs.getConfig("collectibles");
        if (config == null) {
            throw new NullPointerException("collectibles.yml file doesn't exist");
        }

        collectibles.clear();
        collectibles.put("item",   new CollectibleItemStack(config.getConfigurationSection("item")));
        collectibles.put("ammo",   new Ammo(config.getConfigurationSection("ammo")));
        collectibles.put("health", new Health(config.getConfigurationSection("health")));
        collectibles.put("money",  new Money(config.getConfigurationSection("money")));
        collectibles.put("key",    new Key(config.getConfigurationSection("key")));
        collectibles.put("armor",  new ArmorCollectible(config.getConfigurationSection("armor")));
        LoggerUtil.info("loaded " + collectibles.size() + " collectibles");
    }

    public static boolean collectibleExists(String collectibleId) {
        if (collectibleId == null)
            return false;
        return collectibles.containsKey(collectibleId);
    }

    public static boolean isValidCollectible(Item item, String collectibleId) {
        if (isValidCollectible(item))
            return true;
        IDataContainer itemDataContainer = new DataContainer(item);
        return itemDataContainer.getString("collectible-id").equals(collectibleId);
    }

    public static boolean isValidCollectible(Item item) {
        if (item == null) return false;

        IDataContainer itemDataContainer = new DataContainer(item);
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
        IDataContainer data = new DataContainer(item);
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

    public static IGameEntity spawnAmmoItem(IGame game, Location location, int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").spawnItem(game, location, amount);
    }

    public static IGameEntity dropAmmoItem(IGame game, Location location, int amount) {
        assert collectibles.containsKey("ammo");
        return collectibles.get("ammo").dropItem(game, location, amount);
    }

    public static ItemStack getHealthItem() {
        assert collectibles.containsKey("health");
        return collectibles.get("health").getItemStack();
    }

    public static IGameEntity spawnHealthItem(IGame game, Location location, int amount) {
        assert collectibles.containsKey("health");
        return collectibles.get("health").spawnItem(game, location, amount);
    }

    public static IGameEntity dropHealthItem(IGame game, Location location, int amount) {
        assert collectibles.containsKey("health");
        return collectibles.get("health").dropItem(game, location, amount);
    }

    public static ItemStack getMoneyItem(int amount) {
        assert collectibles.containsKey("money");
        return collectibles.get("money").getItemStack(amount);
    }

    public static IGameEntity spawnMoneyItem(IGame game, Location location, int amount) {
        assert collectibles.containsKey("money");
        return collectibles.get("money").spawnItem(game, location, amount);
    }

    public static IGameEntity dropMoneyItem(IGame game, Location location, int amount) {
        assert collectibles.containsKey("money");
        return collectibles.get("money").dropItem(game, location, amount);
    }

    public static ItemStack getKeyItem(int amount) {
        assert collectibles.containsKey("key");
        return collectibles.get("key").getItemStack(amount);
    }
    public static IGameEntity dropKeyItem(IGame game, Location location, int amount) {
        assert collectibles.containsKey("key");
        return collectibles.get("key").dropItem(game, location, amount);
    }

    public static ItemStack getCollectibleItem(ItemStack itemStack) {
        assert collectibles.containsKey("item");
        return collectibles.get("item").getItemStack();
    }
    public static IGameEntity dropCollectibleItem(IGame game, Location location, ItemStack itemStack, boolean showNameTags) {
        assert collectibles.containsKey("item");
        return collectibles.get("item").dropItem(game, location, 1, itemStack, showNameTags);
    }


    public static ItemStack getArmorItem(int amount) {
        assert collectibles.containsKey("armor");
        return collectibles.get("armor").getItemStack(amount);
    }
    public static IGameEntity dropArmorItem(IGame game, Location location, ItemStack itemStack, boolean showNameTags) {
        assert collectibles.containsKey("armor");
        return collectibles.get("armor").dropItem(game, location, 1, itemStack, showNameTags);
    }
}
