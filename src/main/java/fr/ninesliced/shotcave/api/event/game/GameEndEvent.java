package fr.ninesliced.shotcave.api.event.game;

import fr.ninesliced.shotcave.api.game.EndCause;
import fr.ninesliced.shotcave.api.game.IGame;

public class GameEndEvent extends GameEvent {
    private final EndCause cause;

    public GameEndEvent(IGame game, EndCause cause) {
        super(game);
        this.cause = cause;
    }

    public EndCause getCause() {
        return cause;
    }
}
