package fr.bytebroth.shotcave.event;

import fr.bytebroth.shotcave.manager.GameManager;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTeleportEvent;

public class TeleportEvent implements Listener {
    @EventHandler
    public void cancelEnemyTeleportation(EntityTeleportEvent event) {
        if (event.getEntity().getType().equals(EntityType.PLAYER) || GameManager.getGameEntityStatic(event.getEntity()) == null)
            return;

        event.setCancelled(true);
    }
}
