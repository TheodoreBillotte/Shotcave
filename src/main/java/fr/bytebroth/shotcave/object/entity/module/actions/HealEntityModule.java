package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.DoubleResult;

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
