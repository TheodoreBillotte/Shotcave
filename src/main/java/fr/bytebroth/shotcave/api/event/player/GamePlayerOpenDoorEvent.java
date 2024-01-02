package fr.bytebroth.shotcave.api.event.player;

import fr.bytebroth.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerOpenDoorEvent extends GamePlayerEvent {
    public GamePlayerOpenDoorEvent(IGamePlayer gamePlayer) {
        super(gamePlayer);
    }
}
