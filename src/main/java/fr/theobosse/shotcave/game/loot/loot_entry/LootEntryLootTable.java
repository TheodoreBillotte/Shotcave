package fr.theobosse.shotcave.game.loot.loot_entry;

import fr.theobosse.shotcave.game.loot.LootTableContainer;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;

public class LootEntryLootTable extends LootEntry {
    private final int minAmount;
    private final int maxAmount;
    private final GameMath math;
    private LootTableContainer lootTable;

    public LootEntryLootTable(ConfigurationSection config) {
        super(config);

        Vector2i amounts = ConfigUtils.getRange(config, "amount", 1);
        this.minAmount = amounts.x;
        this.maxAmount = amounts.y;
        this.math = new GameMath(new Random());

        String lootTableId = config.getString("loot-id");
        if (lootTableId == null) {
            LoggerUtil.warning("LootEntryLootTable.<init>: loot table id is null. Aborting.");
            return;
        }

        YamlConfiguration yamlConfig = Configs.getConfig("loottables");
        if (yamlConfig == null) {
            LoggerUtil.warning("LootEntryLootTable.<init>: cannot find loottables.yml. Aborting.");
            return;
        }
        if (!yamlConfig.contains(lootTableId)) {
            LoggerUtil.warning("LootEntryLootTable.<init>: cannot find '" + lootTableId + "' field in '" + config.getName() + "'. Aborting.");
            return;
        }
        if (yamlConfig.getConfigurationSection(lootTableId) == null) {
            LoggerUtil.warning("LootEntryLootTable.<init>: config section '" + lootTableId + "' returns null in '" + config.getName() + "'. Aborting.");
            return;
        }

        this.lootTable = new LootTableContainer(Objects.requireNonNull(yamlConfig.getConfigurationSection(lootTableId)));
    }

    public ItemStack getItemStack() {
        // TODO: make getItemStack return a List instead of this madness
        LoggerUtil.warning("LootEntryLootTable.getItemStack called; returning null, please call getItemStackList instead.");
        return null;
    }

    public ArrayList<ItemStack> getItemStackList() {
        ArrayList<ItemStack> list = new ArrayList<>();
        int amount = math.randint(this.minAmount, this.maxAmount);

        for (int i = 0; i < amount; i++)
            list.addAll(this.lootTable.getRandomItems());
        return list;
    }

    public ArrayList<Item> dropItems(Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        int amount = math.randint(this.minAmount, this.maxAmount);
        for (int i = 0; i < amount; i++) {
            drops.addAll(this.lootTable.dropRandomItems(location, showNametags));
        }
        return drops;
    }
}
