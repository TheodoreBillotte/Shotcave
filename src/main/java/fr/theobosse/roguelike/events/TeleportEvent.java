package fr.theobosse.roguelike.events;

import org.bukkit.entity.Enderman;
import org.bukkit.entity.Shulker;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTeleportEvent;

public class TeleportEvent implements Listener {
    @EventHandler
    public void opened(EntityTeleportEvent event) {
        if (event.getEntity() instanceof Wolf || event.getEntity() instanceof Shulker || event.getEntity() instanceof Enderman) {
            event.setCancelled(true);
        }
    }
}
