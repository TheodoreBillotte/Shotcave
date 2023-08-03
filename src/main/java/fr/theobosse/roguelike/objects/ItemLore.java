package fr.theobosse.roguelike.objects;

import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ItemLore {
    private ArrayList<ArrayList<String>> loreBuckets;
    private int capacity;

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

    public void clear(int bucket) {
        this.loreBuckets.get(bucket).clear();
    }

    public void applyLore(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        assert itemMeta != null;

        ArrayList<String> lore;
        if (itemMeta.hasLore())
            lore = (ArrayList<String>) itemMeta.getLore(); //new ArrayList<>();
        else
            lore = new ArrayList<>();

        for (int i=0; i < capacity; i++) {
            lore.addAll(loreBuckets.get(i));
        }

        itemMeta.setLore(lore);
        itemStack.setItemMeta(itemMeta);
    }
}
