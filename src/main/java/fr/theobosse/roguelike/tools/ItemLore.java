package fr.theobosse.roguelike.tools;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class ItemLore {
    private final ArrayList<ArrayList<String>> loreBuckets;
    private final int capacity;

    public ItemLore() {
        this(32);
    }

    public ItemLore(int capacity) {
        this.capacity = capacity;
        this.loreBuckets = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++) {
            this.loreBuckets.add(i, new ArrayList<>());
        }
    }

    public void add(String text, int bucket) {
        this.loreBuckets.get(bucket).add(text);
    }

    public void clearBucket(int bucket) {
        this.loreBuckets.get(bucket).clear();
    }

    public void applyLore(@NotNull ItemStack itemStack) {
        applyLore(itemStack, false);
    }

    public void applyLore(ItemStack itemStack, boolean clearLore) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            DebugUtil.warning("ItemLore.applyLore: attempt to get null ItemMeta of ItemStack '" + itemStack + "'");
            return;
        }

        ArrayList<String> lore;
        if (clearLore)
            lore = new ArrayList<>();
        else
            lore = getItemStackLore(itemStack);

        for (int i = 0; i < capacity; i++) {
            lore.addAll(loreBuckets.get(i));
        }

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
    }

    public ArrayList<String> getItemStackLore(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        assert itemMeta != null;

        ArrayList<String> lore;
        if (itemMeta.hasLore())
            lore = (ArrayList<String>) itemMeta.getLore(); //new ArrayList<>();
        else
            lore = new ArrayList<>();
        assert lore != null;

        return lore;
    }
}
