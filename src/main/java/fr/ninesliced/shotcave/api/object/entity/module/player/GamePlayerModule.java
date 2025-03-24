package fr.ninesliced.shotcave.api.object.entity.module.player;

import fr.ninesliced.shotcave.variables.ConfigurationContext;

public abstract class GamePlayerModule extends GamePlayerAction {
    public GamePlayerModule(ConfigurationContext section) {
        super(section);
    }

       ///////////////////////////
     ///     Player Events    ///
    ///////////////////////////

    public void onBuyItem() {}
    public void onDropItem() {}
    public void onPickupItem() {}
    public void onDeath() {}
    public void onFaint() {}
    public void onRevived() {}
    public void onReviveAnotherPlayer() {}
    public void onRespawn() {}
    public void onKill() {}
    public void onOpenDoor() {}
    public void onOpenCrate() {}
    public void onShoot() {}
}
