package fr.bytebroth.shotcave.api.event.player;

import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerDeathEvent extends GamePlayerEvent {
    public GamePlayerDeathEvent(IGamePlayer gamePlayer) {
        super(gamePlayer);
    }
}
