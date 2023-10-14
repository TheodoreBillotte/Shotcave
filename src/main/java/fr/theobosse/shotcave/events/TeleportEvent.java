package fr.theobosse.shotcave.events;

import fr.theobosse.shotcave.objects.enemies.Enemy;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTeleportEvent;

public class TeleportEvent implements Listener {
    @EventHandler
    public void cancelEnemyTeleportation(EntityTeleportEvent event) {
        if (!Enemy.isEnemy(event.getEntity())) return;
        event.setCancelled(true);
    }
}
