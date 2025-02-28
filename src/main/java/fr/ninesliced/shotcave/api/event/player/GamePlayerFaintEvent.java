package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.game.death.ICorpse;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerFaintEvent extends GamePlayerEvent {
    private final ICorpse corpse;

    public GamePlayerFaintEvent(IGamePlayer gamePlayer, ICorpse corpse) {
        super(gamePlayer);
        this.corpse = corpse;
    }

    public ICorpse getCorpse() {
        return corpse;
    }
}
