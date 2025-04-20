package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import org.bukkit.event.Cancellable;

public class GamePlayerShootEvent extends GamePlayerEvent implements Cancellable {

    private final IGunObject gun;
    private boolean cancel = false;

    public GamePlayerShootEvent(IGamePlayer gamePlayer, IGunObject gun) {
        super(gamePlayer);
        this.gun = gun;
    }

    public IGunObject getGun() {
        return gun;
    }

    @Override
    public boolean isCancelled() {
        return cancel;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancel = cancel;
    }
}
