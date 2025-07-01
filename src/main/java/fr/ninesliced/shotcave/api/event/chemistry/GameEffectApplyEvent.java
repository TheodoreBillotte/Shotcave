package fr.ninesliced.shotcave.api.event.chemistry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;

public class GameEffectApplyEvent extends GameEffectEvent {
    public GameEffectApplyEvent(IGameEffectObject effect) {
        super(effect);
    }
}
