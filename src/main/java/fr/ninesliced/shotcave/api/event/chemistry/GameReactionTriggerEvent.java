package fr.ninesliced.shotcave.api.event.chemistry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReactionObject;

public class GameReactionTriggerEvent extends GameReactionEvent {
    public GameReactionTriggerEvent(IGameReactionObject reaction) {
        super(reaction);
    }
}
