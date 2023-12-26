package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.DoubleResult;
import org.bukkit.configuration.ConfigurationSection;

public class HealEntityModule extends GameEntityModule {
    private DoubleResult heal;

    public HealEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        heal = section.getDouble("heal", 1);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;

        livingEntity.addHealth(heal.get(variablesPackage));
    }
}
