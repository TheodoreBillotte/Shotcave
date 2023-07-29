package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.death.Corpse;
import fr.theobosse.roguelike.objects.PlayerManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public class PlayerEvent implements Listener {
    @EventHandler
    public void disableOffHand(PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        PlayerManager.onFaint(player);
    }

}
