package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.GameEffectParameterListResult;

import java.util.List;

public class AddCustomEffectEntityModule extends GameAction {

    private GameEffectParameterListResult effectsResult;

    public AddCustomEffectEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.effectsResult = section.getGameEffectParameterList("");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity gameEntity = ModuleUtil.getEntityFromEvent(event);
        List<GameEffectParameter> effects = effectsResult.get(variablesPackage);

        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        effects.forEach(effect -> livingEntity.applyEffect(effect.effect(), gameEntity, effect.duration()));
    }
}
