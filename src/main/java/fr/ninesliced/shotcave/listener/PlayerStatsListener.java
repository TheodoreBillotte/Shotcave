package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.player.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class PlayerStatsListener implements Listener {
    @EventHandler
    public void onGamePlayerKillGameLivingEntity(GamePlayerKillGameLivingEntityEvent event) {
        event.getGamePlayer().getStats().incrementKills();
        if (event.getVictim().isBoss())
            event.getGamePlayer().getStats().incrementBossKills();
    }

    @EventHandler
    public void onGamePlayerDeath(GamePlayerDeathEvent event) {
        event.getGamePlayer().getStats().incrementDeaths();
    }

    @EventHandler
    public void onGamePlayerFaint(GamePlayerFaintEvent event) {
        event.getGamePlayer().getStats().incrementFaints();
    }

    @EventHandler
    public void onGamePlayerRevive(GamePlayerReviveEvent event) {
        event.getGamePlayer().getStats().incrementRevives();
    }

    @EventHandler
    public void onGamePlayerDamageGameLivingEntity(GamePlayerDamageGameEntityEvent event) {
        event.getGamePlayer().getStats().incrementDamageDealt(event.getDamage());
    }

    @EventHandler
    public void onGamePlayerDamagedByEntity(GamePlayerDamagedByGameLivingEntityEvent event) {
        event.getGamePlayer().getStats().incrementDamageTaken(event.getDamage());
    }

    @EventHandler
    public void onGamePlayerRegenerate(GamePlayerRegenerateEvent event) {
        event.getGamePlayer().getStats().incrementDamageHealed(event.getAmount());
    }

    @EventHandler
    public void onGamePlayerOpenLootCrate(GamePlayerOpenLootCrateEvent event) {
        event.getGamePlayer().getStats().incrementLootcrateOpened();
    }

    @EventHandler
    public void onGamePlayerBuy(GamePlayerBuyEvent event) {
        event.getGamePlayer().getStats().incrementBoughtItems();
        event.getGamePlayer().getStats().incrementMoneySpent(event.getPrice());
    }

    @EventHandler
    public void onGamePlayerPickUpCollectible(GamePlayerPickUpCollectibleEvent event) {
        if (event.getCollectible().getCollectibleId().equals("money"))
            event.getGamePlayer().getStats().incrementMoneyEarned(event.getAmount());
    }

    @EventHandler
    public void onGamePlayerOpenDoor(GamePlayerOpenDoorEvent event) {
        event.getGamePlayer().getStats().incrementOpenedDoors();
    }
}
