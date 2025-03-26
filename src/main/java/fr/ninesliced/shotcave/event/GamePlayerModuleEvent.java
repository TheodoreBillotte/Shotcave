package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.player.*;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.entity.module.player.GamePlayerModule;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GamePlayerModuleEvent implements Listener {

    @EventHandler
    public void onGamePlayerBuy(GamePlayerBuyEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onBuy(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerDrop(GamePlayerDropEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onDrop(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerPickUpCollectible(GamePlayerPickUpCollectibleEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onPickup(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerDeath(GamePlayerDeathEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onDeath(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerFaint(GamePlayerFaintEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onFaint(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerRevive(GamePlayerReviveEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onRevive(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerReviving(GamePlayerRevivingEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onReviving(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerKillGameLivingEntity(GamePlayerKillGameLivingEntityEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onKill(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerOpenDoor(GamePlayerOpenDoorEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onOpenDoor(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerOpenLootCrate(GamePlayerOpenLootCrateEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onOpenCrate(event, new VariablesPackage(gamePlayer))));
    }

    @EventHandler
    public void onGamePlayerShoot(GamePlayerShootEvent event) {
        IGamePlayer gamePlayer = event.getGamePlayer();
        ArmorManager.getFullArmor(gamePlayer)
                .forEach(m -> m.getModules(GamePlayerModule.class)
                        .forEach(module -> module.onShoot(event, new VariablesPackage(gamePlayer))));
    }

}
