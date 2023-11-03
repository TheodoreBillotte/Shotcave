package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.objects.entities.IGamePlayer;

public class GamePlayerDeathEvent extends GamePlayerEvent {
    public GamePlayerDeathEvent(IGamePlayer gamePlayer) {
        super(gamePlayer);
    }
}
