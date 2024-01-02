package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.game.loot.LootTableManager;
import fr.bytebroth.shotcave.object.entity.module.tools.GameEntityEquipment;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class EquipmentEntityModule extends GameEntityModule {

    public GameEntityEquipment equipment = new GameEntityEquipment();

    public EquipmentEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        if (section.contains("helmet"))
            equipment.setHelmet(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("helmet"))
            );
        if (section.contains("chestplate"))
            equipment.setChestplate(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("chestplate"))
            );
        if (section.contains("leggings"))
            equipment.setLeggings(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("leggings"))
            );
        if (section.contains("boots"))
            equipment.setBoots(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("boots"))
            );
        if (section.contains("main"))
            equipment.setMainHand(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("main"))
            );
        if (section.contains("offhand"))
            equipment.setOffHand(
                    LootTableManager.getItemFromLootEntry(section.getConfigurationSection("offhand"))
            );
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity living))
            return;

        equipment.equip(living.getLivingEntity());
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }

    public GameEntityEquipment getEquipment() {
        return equipment;
    }
}
