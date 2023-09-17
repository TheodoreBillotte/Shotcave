package fr.theobosse.roguelike.loot;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.collectibles.CollectibleItem;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Objects;

abstract class LootEntry {
    private final double probability;
    private final int weight;

    private final int minAmount;
    private final int maxAmount;


    public LootEntry(ConfigurationSection config) {
        this.probability = config.getDouble("probability", 0.0) / 100.0;
        this.weight = config.getInt("weight", 0);

        Vector2i amounts = ConfigUtils.getRange(config, "amount", 1);
        this.minAmount = amounts.x;
        this.maxAmount = amounts.y;
    }

    public abstract ItemStack getItemStack();

    public ArrayList<Item> dropItems(Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();

        assert location.getWorld() != null;
        ItemStack itemStack = this.getItemStack();
        Item item = location.getWorld().dropItem(location, itemStack);
        item.setGlowing(true);
        item.teleport(location.clone().add(0.5, 0.5, 0.5));

        drops.add(item);
        return drops;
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


abstract class LootEntryCollectible extends LootEntry {
    private final String collectibleId;
    private final Collectible collectible;

    public LootEntryCollectible(ConfigurationSection config, String collectibleId) {
        super(config);

        this.collectibleId = collectibleId;

        assert Collectible.collectibles.containsKey(this.collectibleId);
        this.collectible = Collectible.collectibles.get(collectibleId);
    }

    public ItemStack getItemStack() {
        int amount = this.getRandomAmount();
        return this.collectible.getItemStack();
    }

    @Override
    public ArrayList<Item> dropItems(Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        drops.add(
                this.collectible.dropItem(location, this.getRandomAmount(), showNametags)
        );
        return drops;
    }
}

class LootEntryCollectibleItem extends LootEntryCollectible {

    private final ItemBuilder itemBuilder;

    public LootEntryCollectibleItem(ConfigurationSection config) {
        super(config, "item");

        this.itemBuilder = new ItemBuilder(config);
    }

    public ItemStack getItemStack() {
        int amount = getRandomAmount();
        ItemStack itemStack = this.itemBuilder.setQuantity(amount).getItem();
        return itemStack;
        //        return Collectible.getCollectibleItem(itemStack);
    }

    public ArrayList<Item> dropItems(Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        ItemStack itemStack = getItemStack();
        drops.add(
                CollectibleItem.dropCollectibleItem(location, itemStack, showNametags)
        );
        return drops;
    }
}

class LootEntryWeapon extends LootEntryCollectibleItem {
    private final String weaponType;

    public LootEntryWeapon(ConfigurationSection config) {
        super(config);
        this.weaponType = config.getString("weapon-type", "Pistol");
    }

    public ItemStack getItemStack() {
        Weapon weapon = Weapon.getWeapon(this.weaponType);
        if (weapon == null) {
            DebugUtil.warning("LootEntryWeapon.getItemStack: weapon of type '" + this.weaponType + "' is null. Returning null.");
            return null;
        }
        return weapon.build(); // /!\ may be null
    }
}

class LootEntryArmor extends LootEntryCollectibleItem {
    private final String armorType;

    public LootEntryArmor(ConfigurationSection config) {
        super(config);
        this.armorType = config.getString("armor-type", "RookieChestplate");
    }

    public ItemStack getItemStack() {
        Armor armor = Armor.getArmor(this.armorType);
        if (armor == null) {
            DebugUtil.warning("LootEntryArmor.getItemStack: armor of type '" + this.armorType + "' is null. Returning null.");
            return null;
        }
        return armor.build(); // /!\ may be null
    }
}

class LootEntryAmmo extends LootEntryCollectible {
    public LootEntryAmmo(ConfigurationSection config) {
        super(config, "ammo");
    }
}


class LootEntryHealth extends LootEntryCollectible {
    public LootEntryHealth(ConfigurationSection config) {
        super(config, "health");
    }
}

class LootEntryMoney extends LootEntryCollectible {
    public LootEntryMoney(ConfigurationSection config) {
        super(config, "money");
    }
}

class LootEntryKey extends LootEntryCollectible {
    public LootEntryKey(ConfigurationSection config) {
        super(config, "key");
    }
}

class LootEntryLootTable extends LootEntry {
    private final int minAmount;
    private final int maxAmount;
    private LootTableManager lootTable;

    public LootEntryLootTable(ConfigurationSection config) {
        super(config);

        Vector2i amounts = ConfigUtils.getRange(config, "amount", 1);
        this.minAmount = amounts.x;
        this.maxAmount = amounts.y;

        String lootTableId = config.getString("loot-id");
        if (lootTableId == null) {
            DebugUtil.warning("LootEntryLootTable.<init>: loot table id is null. Aborting.");
            return;
        }

        YamlConfiguration yamlConfig = Configs.getConfig("loots");
        if (yamlConfig == null) {
            DebugUtil.warning("LootEntryLootTable.<init>: cannot find loots.yml. Aborting.");
            return;
        }
        if (!yamlConfig.contains(lootTableId)) {
            DebugUtil.warning("LootEntryLootTable.<init>: cannot find '" + lootTableId + "' field in '" + config.getName() + "'. Aborting.");
            return;
        }
        if (yamlConfig.getConfigurationSection(lootTableId) == null) {
            DebugUtil.warning("LootEntryLootTable.<init>: config section '" + lootTableId + "' returns null in '" + config.getName() + "'. Aborting.");
            return;
        }

        this.lootTable = new LootTableManager(Objects.requireNonNull(yamlConfig.getConfigurationSection(lootTableId)));
    }

    public ItemStack getItemStack() {
        // TODO: make getItemStack return a List instead of this madness
        DebugUtil.warning("LootEntryLootTable.getItemStack called; returning null, please call getItemStackList instead.");
        return null;
    }

    public ArrayList<ItemStack> getItemStackList() {
        ArrayList<ItemStack> list = new ArrayList<>();
        int amount = GameMath.randint(this.minAmount, this.maxAmount);
        for (int i = 0; i < amount; i++) {
            list.addAll(this.lootTable.getRandomItems());
        }
        return list;
    }

    public ArrayList<Item> dropItems(Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        int amount = GameMath.randint(this.minAmount, this.maxAmount);
        for (int i = 0; i < amount; i++) {
            drops.addAll(this.lootTable.dropRandomItems(location, showNametags));
        }
        return drops;
    }
}