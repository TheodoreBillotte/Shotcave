package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerDeathEvent extends GamePlayerEvent {
    public GamePlayerDeathEvent(IGamePlayer gamePlayer) {
        super(gamePlayer);
    }
}
