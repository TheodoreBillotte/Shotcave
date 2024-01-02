package fr.bytebroth.shotcave.api.event.game;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.game.ILevel;

public class GameLevelClearedEvent extends GameEvent {
    private final ILevel level;

    public GameLevelClearedEvent(IGame game) {
        super(game);
        this.level = game.getLevel();
    }

    public ILevel getLevel() {
        return level;
    }
}
