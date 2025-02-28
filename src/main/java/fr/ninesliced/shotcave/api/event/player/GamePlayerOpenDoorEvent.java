package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerOpenDoorEvent extends GamePlayerEvent {
    public GamePlayerOpenDoorEvent(IGamePlayer gamePlayer) {
        super(gamePlayer);
    }
}
