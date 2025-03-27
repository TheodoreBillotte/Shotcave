package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.player.*;
import fr.ninesliced.shotcave.api.object.module.player.GamePlayerModule;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GamePlayerModuleEvent implements Listener {

    @EventHandler
    public void onGamePlayerBuy(GamePlayerBuyEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onBuy);
    }

    @EventHandler
    public void onGamePlayerDrop(GamePlayerDropEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onDrop);
    }

    @EventHandler
    public void onGamePlayerPickUpCollectible(GamePlayerPickUpCollectibleEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onPickup);
    }

    @EventHandler
    public void onGamePlayerDeath(GamePlayerDeathEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onDeath);
    }

    @EventHandler
    public void onGamePlayerFaint(GamePlayerFaintEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onFaint);
    }

    @EventHandler
    public void onGamePlayerRevive(GamePlayerReviveEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onRevive);
    }

    @EventHandler
    public void onGamePlayerReviving(GamePlayerRevivingEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onReviving);
    }

    @EventHandler
    public void onGamePlayerKillGameLivingEntity(GamePlayerKillGameLivingEntityEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onKill);
    }

    @EventHandler
    public void onGamePlayerOpenDoor(GamePlayerOpenDoorEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onOpenDoor);
    }

    @EventHandler
    public void onGamePlayerOpenLootCrate(GamePlayerOpenLootCrateEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onOpenCrate);
    }

    @EventHandler
    public void onGamePlayerShoot(GamePlayerShootEvent event) {
        ModuleUtil.callModuleEvent(event, GamePlayerModule.class, GamePlayerModule::onShoot);
    }

}
