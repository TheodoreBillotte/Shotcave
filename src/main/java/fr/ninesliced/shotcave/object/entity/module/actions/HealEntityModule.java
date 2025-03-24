package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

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
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;

        livingEntity.addHealth(heal.get(variablesPackage));
    }
}
