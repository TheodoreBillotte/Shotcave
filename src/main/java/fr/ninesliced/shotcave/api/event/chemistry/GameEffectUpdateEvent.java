package fr.ninesliced.shotcave.api.event.chemistry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;

public class GameEffectUpdateEvent extends GameEffectEvent {
    public GameEffectUpdateEvent(IGameEffectObject effect) {
        super(effect);
    }
}
