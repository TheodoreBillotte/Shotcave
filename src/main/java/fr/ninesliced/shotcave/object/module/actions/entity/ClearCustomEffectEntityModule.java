package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public class ClearCustomEffectEntityModule extends GameAction {

    public ClearCustomEffectEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {

    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity gameEntity = ModuleUtil.getEntityFromEvent(event);

        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        livingEntity.getEffects().forEach(effect -> livingEntity.removeEffect(effect.getEffect()));
    }
}
