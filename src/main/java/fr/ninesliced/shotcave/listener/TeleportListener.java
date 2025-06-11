package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.manager.GameManager;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTeleportEvent;

public class TeleportListener implements Listener {
    @EventHandler
    public void cancelEnemyTeleportation(EntityTeleportEvent event) {
        EntityType type = event.getEntity().getType();
        if (!(type.equals(EntityType.SHULKER) || type.equals(EntityType.ENDERMAN) || type.equals(EntityType.ENDERMITE)) ||
                GameManager.getInstance().getGameEntity(event.getEntity()) == null)
            return;

        event.setCancelled(true);
    }
}
