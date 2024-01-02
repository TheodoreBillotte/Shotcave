package fr.bytebroth.shotcave.api.event.player;

import fr.bytebroth.shotcave.api.game.death.ICorpse;
import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;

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
