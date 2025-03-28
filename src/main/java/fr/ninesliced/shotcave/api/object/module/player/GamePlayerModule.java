package fr.ninesliced.shotcave.api.object.module.player;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.event.player.*;
import fr.ninesliced.shotcave.api.object.module.entity.IGameEntityModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GamePlayerModule extends GamePlayerAction implements IGameEntityModule {
    public GamePlayerModule(ConfigurationContext section) {
        super(section);
    }

       ///////////////////////////
     //     ENTITY EVENTS     //
    ///////////////////////////

    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {}
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {}
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {}
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {}
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {}
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {}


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
