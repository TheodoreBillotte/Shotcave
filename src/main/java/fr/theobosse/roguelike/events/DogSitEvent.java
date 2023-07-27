package fr.theobosse.roguelike.events;

import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

public class DogSitEvent implements Listener {
    @EventHandler
    public void  DogSitEvent(PlayerInteractAtEntityEvent event){
        if (event.getRightClicked().getType().equals(EntityType.WOLF)){
            Wolf wolf = (Wolf) event.getRightClicked();
            wolf.setSitting(false);
        }
    }
}
