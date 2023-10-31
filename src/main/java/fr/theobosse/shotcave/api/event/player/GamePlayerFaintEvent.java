package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;
import fr.theobosse.shotcave.api.game.death.ICorpse;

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
