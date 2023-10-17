package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.objects.entities.GameAlly;
import fr.theobosse.shotcave.objects.entities.GameEnemy;
import fr.theobosse.shotcave.objects.entities.GameEntity;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import jline.internal.Nullable;
import org.bukkit.entity.Entity;

public class EntityManager {

    /**
     * Get a game entity from a minecraft entity
     * maybe cast to IGameLivingEntity, IEnemy or IAlly depending on the entity
     * @param entity
     * @return IGameEntity or null if not a game entity
     */
    @Nullable
    public static IGameEntity getGameEntity(Entity entity) {
        MobConfig configEnemy = MobConfig.getConfigEntity(entity);
        DataManager data = new DataManager(entity);

        try {
            if (configEnemy == null || GameManager.getGame(data.getString("game")) == null)
                return null;
            if (configEnemy.getMaxHealth() != -1)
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

    public static IGameLivingEntity getGameLivingEntity(Entity entity) {
        IGameEntity gameEntity = getGameEntity(entity);
        if (gameEntity instanceof IGameLivingEntity livingEntity)
            return livingEntity;
        return null;
    }
}
