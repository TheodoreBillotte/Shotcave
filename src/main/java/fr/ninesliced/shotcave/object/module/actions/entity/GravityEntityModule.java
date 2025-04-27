package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class GravityEntityModule extends GameAction {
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
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof IGameLivingEntity livingEntity))
            return;

        livingEntity.setGravity(gravity.get(variablesPackage));
    }
}
