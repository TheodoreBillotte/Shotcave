package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.manager.EntityManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTeleportEvent;

public class TeleportEvent implements Listener {
    @EventHandler
    public void cancelEnemyTeleportation(EntityTeleportEvent event) {
        if (EntityManager.getGameEntityStatic(event.getEntity()) == null) return;
        event.setCancelled(true);
    }
}
