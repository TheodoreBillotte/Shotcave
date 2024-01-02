package fr.bytebroth.shotcave.api.manager;

import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import org.bukkit.entity.Entity;

import javax.annotation.Nullable;

public interface IEntityManager {

    /**
     * Get a game entity from a minecraft entity
     * maybe cast to IGameLivingEntity, IEnemy or IAlly depending on the entity
     * @param entity
     * @return IGameEntity or null if not a game entity
     */
    @Nullable
    IGameEntity getGameEntity(Entity entity);
    IGameLivingEntity getGameLivingEntity(Entity entity);

}
