package fr.ninesliced.shotcave.game.loot.loot_entry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.game.loot.LootTableContainer;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;

public class LootEntryLootTable extends LootEntry {
    private final GameMath math;
    private LootTableContainer lootTable;

    public LootEntryLootTable(ConfigurationSection config) {
        super(config);

        Vector2i amounts = ConfigUtils.getRangeInt(config, "amount", 1);
        this.math = new GameMath(new Random());

        String lootTableId = config.getString("loot-id");
        if (lootTableId == null) {
            LoggerUtil.warning("LootEntryLootTable.<init>: loot table id inside '" + config.getCurrentPath() + "' is null. Aborting.");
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

    @Override
    public ItemStack getItemStack(IGame game) {
        // TODO: make getItemStack return a List instead of this madness
        LoggerUtil.warning("LootEntryLootTable.getItemStack called; returning null, please call getItemStackList instead.");
        return null;
    }


    public ArrayList<ItemStack> getItemStackList(IGame game) {
        ArrayList<ItemStack> list = new ArrayList<>();
        int amount = getRandomAmount(game);

        for (int i = 0; i < amount; i++)
            list.addAll(this.lootTable.getRandomItems(game));
        return list;
    }

    @Override
    public ArrayList<IGameEntity> dropItems(IGame game, Location location, boolean showNametags) {
        ArrayList<IGameEntity> drops = new ArrayList<>();
        int amount = getRandomAmount(game);
        for (int i = 0; i < amount; i++) {
            drops.addAll(this.lootTable.dropRandomItems(game, location, showNametags));
        }
        return drops;
    }
}
