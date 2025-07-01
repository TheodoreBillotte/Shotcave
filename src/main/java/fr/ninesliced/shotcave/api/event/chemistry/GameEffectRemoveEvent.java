package fr.ninesliced.shotcave.api.event.chemistry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;

public class GameEffectRemoveEvent extends GameEffectEvent {
    public GameEffectRemoveEvent(IGameEffectObject effect) {
        super(effect);
    }
}
