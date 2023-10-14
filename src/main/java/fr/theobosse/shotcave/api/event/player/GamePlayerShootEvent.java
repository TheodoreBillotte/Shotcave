package fr.theobosse.shotcave.api.event.player;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.objects.weapons.IGun;

public class GamePlayerShootEvent extends GamePlayerEvent {

    private final IGun gun;

    public GamePlayerShootEvent(IGamePlayer gamePlayer, IGun gun) {
        super(gamePlayer);
        this.gun = gun;
    }

    public IGun getGun() {
        return gun;
    }
}
