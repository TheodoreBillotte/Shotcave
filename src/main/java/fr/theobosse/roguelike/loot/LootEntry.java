package fr.theobosse.roguelike.loot;

import fr.theobosse.roguelike.objects.Ammo;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

class LootEntry {
    private final double probability;
    private final int weight;

    private final int minAmount;
    private final int maxAmount;

    public LootEntry(ConfigurationSection config) {
        this.probability = config.getDouble("probability", 0.0) / 100.0;
        this.weight = config.getInt("weight", 0);

        List<Integer> amounts = config.getIntegerList("amount");
        if (amounts.size() == 2) {
            this.minAmount = amounts.get(0);
            this.maxAmount = amounts.get(1);
        } else {
            this.minAmount = 1;
            this.maxAmount = 1;
        }
    }

    public ItemStack getItemStack() {
        // Implement in subclass
        return null;
    }

    public void dropItem(Location location) {
        assert location.getWorld() != null;
        Item item = location.getWorld().dropItem(location, this.getItemStack());
        item.setGlowing(true);
    }

    public int getRandomAmount() {
        return GameMath.randint(this.getMinAmount(), this.getMaxAmount());
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public double getProbability() {
        return probability;
    }

    public int getWeight() {
        return weight;
    }
}


class LootEntryEmpty extends LootEntry {
    public LootEntryEmpty(ConfigurationSection config) {
        super(config);
    }

    public ItemStack getItemStack() {
        return new ItemStack(Material.AIR);
    }
}


class LootEntryItem extends LootEntry {
    private final Material itemType;

    public LootEntryItem(ConfigurationSection config) {
        super(config);

        this.itemType = Material.getMaterial(config.getString("item-type", "BARRIER"));
    }

    public ItemStack getItemStack() {
        int amount = getRandomAmount();
        ItemStack itemStack = new ItemStack(this.itemType, amount);
        DataManager dataManager = new DataManager(itemStack);
        dataManager.setString("type", "loot");
        return itemStack;
    }
}

class LootEntryWeapon extends LootEntry {
    private final String weaponType;

    public LootEntryWeapon(ConfigurationSection config) {
        super(config);
        this.weaponType = config.getString("weapon-type", "Pistol");
    }

    public ItemStack getItemStack() {
        Weapon weapon = Weapon.getWeapon(this.weaponType);
        if (weapon == null)
            return null;
        return weapon.build(); // /!\ may be null
    }
}

class LootEntryAmmo extends LootEntry {
    private final int valuePerItem;

    public LootEntryAmmo(ConfigurationSection config) {
        super(config);
        this.valuePerItem = config.getInt("value-per-item", 1);
    }

    public ItemStack getItemStack() {
        int amount = this.getRandomAmount();
        return Ammo.getItem(amount);
    }

    public void dropItem(Location location) {
        Ammo.dropItem(location, this.getRandomAmount());
    }

    public int getValuePerItem() {
        return valuePerItem;
    }
}

class LootEntryLootTable extends LootEntry {
    private final LootTableManager lootTable;

    public LootEntryLootTable(ConfigurationSection config) {
        super(config);

        String lootTableId = config.getString("loot-id");
        YamlConfiguration lootConfig = Configs.getConfig("loots");
        if (lootConfig == null || lootTableId == null) {
            this.lootTable = null;
            return;
        }

        ConfigurationSection lootTableConfig = lootConfig.getConfigurationSection(lootTableId);
        if (lootTableConfig == null) {
            this.lootTable = null;
            return;
        }
        this.lootTable = new LootTableManager(lootTableConfig);
    }


    public ArrayList<ItemStack> getItemStackList() {
        return this.lootTable.getRandomItems();
    }

    public void dropItem(Location location) {
        this.lootTable.dropRandomItems(location);
    }
}