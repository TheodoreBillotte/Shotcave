package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.player.*;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GamePlayerModuleListener implements Listener {

    @EventHandler
    public void onGamePlayerBuy(GamePlayerBuyEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerDrop(GamePlayerDropEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerPickUpCollectible(GamePlayerPickUpCollectibleEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerDeath(GamePlayerDeathEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerFaint(GamePlayerFaintEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerRevive(GamePlayerReviveEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerReviving(GamePlayerRevivingEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerKillGameLivingEntity(GamePlayerKillGameLivingEntityEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerOpenDoor(GamePlayerOpenDoorEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerOpenLootCrate(GamePlayerOpenLootCrateEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

    @EventHandler
    public void onGamePlayerShoot(GamePlayerShootEvent event) {
        ModuleUtil.callEntityModuleEvent(event);
    }

}
