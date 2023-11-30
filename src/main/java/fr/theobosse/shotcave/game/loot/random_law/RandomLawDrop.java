package fr.theobosse.shotcave.game.loot.random_law;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.loots.ILootEntry;
import fr.theobosse.shotcave.api.loots.IRandomLaw;
import fr.theobosse.shotcave.game.loot.loot_entry.LootEntryLootTable;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Random;

public class RandomLawDrop implements IRandomLaw {

    public ArrayList<ItemStack> getRandomItems(IGame game, ArrayList<ILootEntry> lootEntries) {
        ArrayList<ItemStack> outItemStacks = new ArrayList<>();
        Random random = new Random();
        for (ILootEntry lootEntry : lootEntries) {
            double probability = lootEntry.getProbability();
            double r = random.nextDouble();
            if (r <= probability) {
                if (lootEntry instanceof LootEntryLootTable lootTable) {
                    ArrayList<ItemStack> entryItemStacks = lootTable.getItemStackList(game);
                    outItemStacks.addAll(entryItemStacks);
                } else {
                    outItemStacks.add(lootEntry.getItemStack(game));
                }
            }
        }
        return outItemStacks;
    }

    public ArrayList<Item> dropRandomItems(IGame game, ArrayList<ILootEntry> lootEntries, Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        Random random = new Random();
        for (ILootEntry lootEntry : lootEntries) {
            double probability = lootEntry.getProbability();
            double r = random.nextDouble();
            if (r <= probability) {
                drops.addAll(lootEntry.dropItems(game, location, showNametags));
            }
        }
        return drops;
    }
}
