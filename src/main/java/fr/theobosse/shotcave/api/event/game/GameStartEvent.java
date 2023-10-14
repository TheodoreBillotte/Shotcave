package fr.theobosse.shotcave.api.event.game;

import fr.theobosse.shotcave.api.game.IGame;

public class GameStartEvent extends GameEvent {

    public GameStartEvent(IGame game) {
        super(game);
    }
}
