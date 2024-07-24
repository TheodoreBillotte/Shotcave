package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.DoubleResult;

public class GravityEntityModule extends GameEntityModule {
    private DoubleResult gravity;

    public GravityEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext context = getSection();

        gravity = context.getDouble("gravity");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;

        livingEntity.setGravity(gravity.get(variablesPackage));
    }
}
