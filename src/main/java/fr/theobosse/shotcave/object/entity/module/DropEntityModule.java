package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.loots.ILootTableContainer;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.game.loot.LootTableManager;
import org.bukkit.configuration.ConfigurationSection;

public class DropEntityModule extends GameEntityModule {
    private String lootID;

    public DropEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        this.lootID = section.getString("drop", null);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (lootID == null)
            return;
        ILootTableContainer lootEntry = LootTableManager.getLootEntry(lootID);
        if (lootEntry == null)
            return;
        lootEntry.dropRandomItems(event.getGame(), event.getGameEntity().getEntity().getLocation());
    }
}
