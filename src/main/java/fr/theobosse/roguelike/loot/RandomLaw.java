package fr.theobosse.roguelike.loot;

import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Random;

// Should this be an interface instead ?
public interface RandomLaw {
    ArrayList<ItemStack> getRandomItems(ArrayList<LootEntry> lootEntries);

    ArrayList<Item> dropRandomItems(ArrayList<LootEntry> lootEntries, Location location, boolean showNametags);
}

// Some code is repeated at times, but I can't find a better way to make this; for now this is good enough
// If this needs to be refactored, then probably make a "getRandomEntries" function.

class RandomLawDrop implements RandomLaw {
    public ArrayList<ItemStack> getRandomItems(ArrayList<LootEntry> lootEntries) {
        ArrayList<ItemStack> outItemStacks = new ArrayList<>();
        Random random = new Random();
        for (LootEntry lootEntry : lootEntries) {
            double probability = lootEntry.getProbability();
            double r = random.nextDouble();
            if (r <= probability) {
                if (lootEntry instanceof LootEntryLootTable) {
                    ArrayList<ItemStack> entryItemStacks = ((LootEntryLootTable) lootEntry).getItemStackList();
                    outItemStacks.addAll(entryItemStacks);
                } else {
                    outItemStacks.add(lootEntry.getItemStack());
                }
            }
        }
        return outItemStacks;
    }

    public ArrayList<Item> dropRandomItems(ArrayList<LootEntry> lootEntries, Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        Random random = new Random();
        for (LootEntry lootEntry : lootEntries) {
            double probability = lootEntry.getProbability();
            double r = random.nextDouble();
            if (r <= probability) {
                drops.addAll(lootEntry.dropItems(location, showNametags));
            }
        }
        return drops;
    }
}

class RandomLawWeighted implements RandomLaw {
    private final int minQuantity;
    private final int maxQuantity;

    public RandomLawWeighted(int minQuantity, int maxQuantity) {
        if (minQuantity == 0 && maxQuantity == 0) {
            DebugUtil.warning("RandomLawWeighted.<init>: called with quantity of 0");
        }
        this.minQuantity = minQuantity;
        this.maxQuantity = maxQuantity;
    }

    public ArrayList<ItemStack> getRandomItems(ArrayList<LootEntry> lootEntries) {
        ArrayList<ItemStack> itemStackList = new ArrayList<>();
        int sumWeights = 0;
        for (LootEntry lootEntry : lootEntries) {
            sumWeights += lootEntry.getWeight();
        }

        if (sumWeights == 0) {
            DebugUtil.warning("RandomLawWeighted.getRandomItems: sum of loot weights is 0");
            return itemStackList;
        }

        int quantity = GameMath.randint(this.minQuantity, this.maxQuantity);
        for (int i = 0; i < quantity; i++) {
            LootEntry lootEntry = this.getRandomWeightedEntry(lootEntries, sumWeights);
            if (lootEntry instanceof LootEntryLootTable) {
                itemStackList.addAll(((LootEntryLootTable) lootEntry).getItemStackList());
            } else {
                itemStackList.add(lootEntry.getItemStack());
            }
        }

        return itemStackList;
    }

    public ArrayList<Item> dropRandomItems(ArrayList<LootEntry> lootEntries, Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        int sumWeights = 0;
        for (LootEntry lootEntry : lootEntries) {
            sumWeights += lootEntry.getWeight();
        }

        int quantity = GameMath.randint(this.minQuantity, this.maxQuantity);
        for (int i = 0; i < quantity; i++) {
            drops.addAll(this.getRandomWeightedEntry(lootEntries, sumWeights).dropItems(location, showNametags));
        }
        return drops;
    }

    private LootEntry getRandomWeightedEntry(ArrayList<LootEntry> lootEntries, int sumWeights) {
        int randomValue = GameMath.randint(1, sumWeights);
        int cursor = 0;
        for (LootEntry lootEntry : lootEntries) {
            int currentWeight = lootEntry.getWeight();
            if (cursor < randomValue && randomValue <= cursor + currentWeight) {
                return lootEntry;
            }
            cursor += currentWeight;
        }

        // Loot table getRandomItem exceeded bounds: this should NEVER happen!
        DebugUtil.warning("RandomLawWeighted.getRandomWeightedEntry: random weighted exceeded bounds; this should NOT happen!! Returning first loot entry in list.");
        return lootEntries.get(0);
    }
}
