package fr.theobosse.shotcave.api.event.entities;

import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import org.bukkit.Material;

public class GameEntitySpawnEvent extends GameEntityEvent {
    public GameEntitySpawnEvent(IGameConfigurableEntity gameEntity) {
        super(gameEntity);
    }
}
