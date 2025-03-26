package fr.ninesliced.shotcave.api.object.entity.module.player;

import fr.ninesliced.shotcave.api.event.player.*;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.player.PlayerRespawnEvent;

public abstract class GamePlayerModule extends GamePlayerAction {
    public GamePlayerModule(ConfigurationContext section) {
        super(section);
    }

       ///////////////////////////
     ///     Player Events    ///
    ///////////////////////////

    public void onBuy(GamePlayerBuyEvent event, VariablesPackage variablesPackage) {}
    public void onDrop(GamePlayerDropEvent event, VariablesPackage variablesPackage) {}
    public void onPickup(GamePlayerPickUpCollectibleEvent event, VariablesPackage variablesPackage) {}
    public void onDeath(GamePlayerDeathEvent event, VariablesPackage variablesPackage) {}
    public void onFaint(GamePlayerFaintEvent event, VariablesPackage variablesPackage) {}
    public void onRevive(GamePlayerReviveEvent event, VariablesPackage variablesPackage) {}
    public void onReviving(GamePlayerRevivingEvent event, VariablesPackage variablesPackage) {}
    public void onKill(GamePlayerKillGameLivingEntityEvent event, VariablesPackage variablesPackage) {}
    public void onOpenDoor(GamePlayerOpenDoorEvent event, VariablesPackage variablesPackage) {}
    public void onOpenCrate(GamePlayerOpenLootCrateEvent event, VariablesPackage variablesPackage) {}
    public void onShoot(GamePlayerShootEvent event, VariablesPackage variablesPackage) {}
}
