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
        //int sum = 0;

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
            }
        }
    }

    public LootTableManager() {
        this.lootEntries = new ArrayList<>();
    }

    public ArrayList<ItemStack> getRandomItems() {
        ArrayList<ItemStack> itemStackList = new ArrayList<>();
        for (LootEntry lootEntry: lootEntries) {
            double probability = lootEntry.getProbability();
            double r = Math.random();
            if (r <= probability) {
                itemStackList.add(lootEntry.getItemStack());
            }
        }
        return itemStackList;
    }


    class LootEntry {
        private final double probability;

        private final int minAmount;
        private final int maxAmount;

        public LootEntry(ConfigurationSection config) {
            this.probability = config.getDouble("probability", 0.0) / 100.0;
            List<Integer> amounts = config.getIntegerList("amount");
            if (amounts.size() == 2) {
                this.minAmount = amounts.get(0);
                this.maxAmount = amounts.get(1);
            } else {
                this.minAmount = 0;
                this.maxAmount = 0;
            }
        }

        public ItemStack getItemStack() {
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

        public double getProbability() {
            return probability;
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

            this.itemType = Material.getMaterial(config.getString("item-type", "DIRT"));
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

        public ItemStack getItemStack() {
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
