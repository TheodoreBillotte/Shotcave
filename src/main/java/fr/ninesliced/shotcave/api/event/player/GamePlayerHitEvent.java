package fr.ninesliced.shotcave.api.event.player;

import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import org.bukkit.event.Cancellable;

public class GamePlayerHitEvent extends GamePlayerEvent implements Cancellable {

    private final IWeaponObject weapon;
    private boolean cancel = false;

    public GamePlayerHitEvent(IGamePlayer gamePlayer, IWeaponObject weapon) {
        super(gamePlayer);
        this.weapon = weapon;
    }

    public IWeaponObject getWeapon() {
        return weapon;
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
