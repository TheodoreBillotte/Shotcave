package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.object.entity.IGamePlayer;

public class GamePlayerOpenDoorEvent extends GamePlayerEvent {
    public GamePlayerOpenDoorEvent(IGamePlayer gamePlayer) {
        super(gamePlayer);
    }
}
