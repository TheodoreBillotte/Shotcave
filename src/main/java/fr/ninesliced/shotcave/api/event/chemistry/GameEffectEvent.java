package fr.ninesliced.shotcave.api.event.chemistry;

import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityEvent;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;

public class GameEffectEvent extends GameLivingEntityEvent {
    private final IGameEffectObject effect;

    public GameEffectEvent(IGameEffectObject effect) {
        super(effect.getEntity());
        this.effect = effect;
    }

    public IGameEffectObject getEffect() {
        return effect;
    }
}
