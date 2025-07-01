package fr.ninesliced.shotcave.api.event.chemistry;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReactionObject;

public class GameReactionEvent extends GameEntityEvent {
    private final IGameReactionObject reaction;

    public GameReactionEvent(IGameReactionObject reaction) {
        super(reaction.getEntity());
        this.reaction = reaction;
    }

    public IGameReactionObject getReaction() {
        return reaction;
    }
}
