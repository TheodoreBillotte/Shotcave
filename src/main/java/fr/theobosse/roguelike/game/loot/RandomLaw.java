package fr.theobosse.roguelike.game.loot;

import fr.theobosse.roguelike.tools.GameMath;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class RandomLaw {
    public ArrayList<ItemStack> getRandomItems(ArrayList<LootEntry> lootEntries) {
        return null;
    }
}

class RandomLawDrop extends RandomLaw {
    public ArrayList<ItemStack> getRandomItems(ArrayList<LootEntry> lootEntries) {
        ArrayList<ItemStack> itemStackList = new ArrayList<>();
        for (LootEntry lootEntry: lootEntries) {
            if (lootEntry instanceof LootEntryLootTable) {
                ArrayList<ItemStack> refItemStacks = ((LootEntryLootTable) lootEntry).getItemStackList();
                itemStackList.addAll(refItemStacks);
            } else {
                double probability = lootEntry.getProbability();
                double r = Math.random();
                if (r <= probability) {
                    itemStackList.add(lootEntry.getItemStack());
                }
            }
        }
        return itemStackList;
    }
}
class RandomLawWeighted extends RandomLaw {
    private final int quantity;
    public RandomLawWeighted(int quantity) {
        this.quantity = quantity;
    }

    public ArrayList<ItemStack> getRandomItems(ArrayList<LootEntry> lootEntries) {
        ArrayList<ItemStack> itemStackList = new ArrayList<>();
        int sumWeights = 0;
        for (LootEntry lootEntry: lootEntries) {
            sumWeights += lootEntry.getWeight();
        }

        for (int i=0; i < this.quantity; i++) {
            itemStackList.add(this.getRandomWieghtedEntry(lootEntries, sumWeights));
        }

        return itemStackList;
    }

    private ItemStack getRandomWieghtedEntry(ArrayList<LootEntry> lootEntries, int sumWeights) {
        int randomValue = GameMath.randint(1, sumWeights);
        int cursor = 0;
        for (LootEntry lootEntry : lootEntries) {
            int currentWeight = lootEntry.getWeight();
            if (cursor < randomValue && randomValue <= cursor + currentWeight) {
                return lootEntry.getItemStack();
            }
            cursor += currentWeight;
        }

        // Loot table getRandomItem exceeded bounds: this should NEVER happen!
        for (Player player: Bukkit.getOnlinePlayers()) {
            player.sendMessage("Random weighted exceeded bounds; this should NOT happen");
        }
        return null;
    }

    public int getQuantity() {
        return quantity;
    }
}
