package fr.theobosse.shotcave.game.loot.random_law;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.loots.ILootEntry;
import fr.theobosse.shotcave.api.loots.IRandomLaw;
import fr.theobosse.shotcave.game.loot.loot_entry.LootEntryLootTable;
import fr.theobosse.shotcave.tool.AmountRange;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Random;

public class RandomLawWeighted implements IRandomLaw {
    private final int minQuantity;
    private final int maxQuantity;
    private final GameMath math;

    public RandomLawWeighted(int minQuantity, int maxQuantity) {
        if (minQuantity == 0 && maxQuantity == 0) {
            LoggerUtil.warning("RandomLawWeighted.<init>: called with quantity of 0");
        }
        this.minQuantity = minQuantity;
        this.maxQuantity = maxQuantity;
        this.math = new GameMath(new Random());
    }

    @Override
    public ArrayList<ItemStack> getRandomItems(IGame game, ArrayList<ILootEntry> lootEntries) {
        ArrayList<ItemStack> itemStackList = new ArrayList<>();
        int sumWeights = 0;
        for (ILootEntry lootEntry : lootEntries) {
            sumWeights += lootEntry.getWeight();
        }

        if (sumWeights == 0) {
            LoggerUtil.warning("RandomLawWeighted.getRandomItems: sum of loot weights is 0");
            return itemStackList;
        }

        int quantity = this.math.randInt(this.minQuantity, this.maxQuantity);
        for (int i = 0; i < quantity; i++) {
            ILootEntry lootEntry = this.getRandomWeightedEntry(lootEntries, sumWeights);
            if (lootEntry instanceof LootEntryLootTable lootTable) {
                itemStackList.addAll(lootTable.getItemStackList(game));
            } else {
                itemStackList.add(lootEntry.getItemStack(game));
            }
        }

        return itemStackList;
    }

    public ArrayList<Item> dropRandomItems(IGame game, ArrayList<ILootEntry> lootEntries, Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        int sumWeights = 0;
        for (ILootEntry lootEntry : lootEntries)
            sumWeights += lootEntry.getWeight();

        int quantity =  this.math.randInt(this.minQuantity, this.maxQuantity);
        for (int i = 0; i < quantity; i++) {
            drops.addAll(this.getRandomWeightedEntry(lootEntries, sumWeights).dropItems(game, location, showNametags));
        }
        return drops;
    }

    private ILootEntry getRandomWeightedEntry(ArrayList<ILootEntry> lootEntries, int sumWeights) {
        int randomValue = math.randInt(1, sumWeights);
        int cursor = 0;
        for (ILootEntry lootEntry : lootEntries) {
            int currentWeight = lootEntry.getWeight();
            if (cursor < randomValue && randomValue <= cursor + currentWeight)
                return lootEntry;
            cursor += currentWeight;
        }

        // Loot table getRandomItem exceeded bounds: this should NEVER happen!
        LoggerUtil.warning("RandomLawWeighted.getRandomWeightedEntry: random weighted exceeded bounds; this should NOT happen!! Returning first loot entry in list.");
        return lootEntries.get(0);
    }
}
