package fr.theobosse.shotcave.game.loot.loot_entry;

import fr.theobosse.shotcave.api.loots.ILootEntry;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Random;

abstract class LootEntry implements ILootEntry {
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
        return new GameMath(new Random()).randint(this.getMinAmount(), this.getMaxAmount());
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


