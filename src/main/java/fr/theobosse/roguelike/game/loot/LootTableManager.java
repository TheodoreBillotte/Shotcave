package fr.theobosse.roguelike.game.loot;

import fr.theobosse.roguelike.game.Ammo;
import fr.theobosse.roguelike.game.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class LootTableManager {
    private ArrayList<LootEntry> lootEntries;
    private int sumWeights;

    public LootTableManager(ConfigurationSection configSection) {
        lootEntries = new ArrayList<>();
        int sum = 0;

        for (String item : configSection.getKeys(false)) {
            ConfigurationSection lootConfig = configSection.getConfigurationSection(item);
            LootType lootType = LootType.valueOf(lootConfig.getString("type", "item"));

            LootEntry lootEntry = null;
            switch (lootType) {
                case EMPTY -> lootEntry = new LootEntryEmpty(lootConfig);
                case ITEM -> lootEntry = new LootEntryItem(lootConfig);
                case WEAPON -> lootEntry = new LootEntryWeapon(lootConfig);
                case AMMO -> lootEntry = new LootEntryAmmo(lootConfig);
            };
            if (lootEntry != null) {
                lootEntries.add(lootEntry);
                sum += lootEntry.getWeight();
            }
        }
        this.sumWeights = sum;
    }

    public LootTableManager() {
        this.lootEntries = new ArrayList<>();
        this.sumWeights = 0;
    }

    public ItemStack getRandomItem() throws Exception {
        int randomValue = GameMath.randint(1, this.sumWeights);
        int weightSum = 0;
        for (LootEntry lootEntry : this.lootEntries) {
            int currentWeight = lootEntry.getWeight();
            if (weightSum < randomValue && randomValue <= weightSum + currentWeight) {
                return lootEntry.getLootItemStack();
            }
            weightSum += currentWeight;
        }

        throw new Exception("Loot table getRandomItem exceeded bounds: this should NOT have happened!");
    }

    class LootEntry {
        private final int weight;

        private final int minAmount;
        private final int maxAmount;

        public LootEntry(ConfigurationSection config) {
            this.weight = config.getInt("weight", 0);
            List<Integer> amounts = config.getIntegerList("amount");
            if (amounts.size() == 2) {
                this.minAmount = amounts.get(0);
                this.maxAmount = amounts.get(1);
            } else {
                this.minAmount = 0;
                this.maxAmount = 0;
            }
        }

        public ItemStack getLootItemStack() {
            // Implement in subclass
            return null;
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

        public int getWeight() {
            return weight;
        }
    }


    class LootEntryEmpty extends LootEntry {
        public LootEntryEmpty(ConfigurationSection config) {
            super(config);
        }

        public ItemStack getLootItemStack() {
            return new ItemStack(Material.AIR);
        }
    }


    class LootEntryItem extends LootEntry {
        private final Material itemType;

        public LootEntryItem(ConfigurationSection config) {
            super(config);

            this.itemType = Material.getMaterial(config.getString("item-type", "DIRT"));
        }

        public ItemStack getLootItemStack() {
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

        public ItemStack getLootItemStack() {
            int amount = getRandomAmount();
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

        public ItemStack getLootItemStack() {
            int amount = this.getRandomAmount();
            return Ammo.getItem(amount);
        }

        public int getValuePerItem() {
            return valuePerItem;
        }
    }

    enum LootType {
        EMPTY, ITEM, WEAPON, AMMO
    }
}
