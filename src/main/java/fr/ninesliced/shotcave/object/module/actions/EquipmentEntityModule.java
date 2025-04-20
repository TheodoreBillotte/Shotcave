package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.game.loot.LootTableManager;
import fr.ninesliced.shotcave.object.module.tools.GameEntityEquipment;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class EquipmentEntityModule extends GameAction {

    public GameEntityEquipment equipment = new GameEntityEquipment();

    public EquipmentEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        if (section.contains("helmet"))
            equipment.setHelmet(section.getConfigurationSection("helmet"));
        if (section.contains("chestplate"))
            equipment.setChestplate(section.getConfigurationSection("chestplate"));
        if (section.contains("leggings"))
            equipment.setLeggings(section.getConfigurationSection("leggings"));
        if (section.contains("boots"))
            equipment.setBoots(section.getConfigurationSection("boots"));
        if (section.contains("main"))
            equipment.setMainHand(section.getConfigurationSection("main"));
        if (section.contains("offhand"))
            equipment.setOffHand(section.getConfigurationSection("offhand"));
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof IGameLivingEntity living))
            return;

        equipment.equip(living);
    }

    public GameEntityEquipment getEquipment() {
        return equipment;
    }
}
