package fr.theobosse.shotcave.manager;

import fr.theobosse.shotcave.api.manager.IEntityManager;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.objects.entities.GameAlly;
import fr.theobosse.shotcave.objects.entities.GameEnemy;
import fr.theobosse.shotcave.objects.entities.GameEntity;
import fr.theobosse.shotcave.tools.DataContainer;
import fr.theobosse.shotcave.tools.LoggerUtil;
import jline.internal.Nullable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class EntityManager implements IEntityManager {

    /**
     * Get a game entity from a minecraft entity
     * maybe cast to IGameLivingEntity, IEnemy or IAlly depending on the entity
     * @param entity
     * @return IGameEntity or null if not a game entity
     */
    @Nullable
    public static IGameEntity getGameEntityStatic(Entity entity) {
        if (entity == null)
            return null;

        if (entity instanceof Player)
            return ShotcaveGameManager.getGamePlayerStatic((Player) entity);

        IMobConfig configEnemy = MobConfigManager.getConfigEntityStatic(entity);
        DataContainer data = new DataContainer(entity);

        try {
            if (configEnemy == null || ShotcaveGameManager.getGameStatic(data.getString("game")) == null)
                return null;
            if (configEnemy.getMaxHealth() != -1 && entity instanceof LivingEntity)
                if (configEnemy.isEnemy())
                    return new GameEnemy(entity);
                else
                    return new GameAlly(entity);
            else
                return new GameEntity(entity);
        } catch (NotAGameEntityException e) {
            LoggerUtil.warning(e.getMessage());
            return null;
        }
    }

    public static IGameLivingEntity getGameLivingEntityStatic(Entity entity) {
        IGameEntity gameEntity = getGameEntityStatic(entity);
        if (gameEntity instanceof IGameLivingEntity livingEntity)
            return livingEntity;
        return null;
    }

    @Nullable
    @Override
    public IGameEntity getGameEntity(Entity entity) {
        return getGameEntityStatic(entity);
    }

    @Override
    public IGameLivingEntity getGameLivingEntity(Entity entity) {
        return getGameLivingEntityStatic(entity);
    }
}
