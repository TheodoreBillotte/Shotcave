package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.exceptions.NotAGameEntityException;
import fr.theobosse.shotcave.objects.entities.GameAlly;
import fr.theobosse.shotcave.objects.entities.GameEnemy;
import fr.theobosse.shotcave.objects.entities.GameEntity;
import fr.theobosse.shotcave.tools.LoggerUtil;
import jline.internal.Nullable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class EntityManager {

    /**
     * Get a game entity from a minecraft entity
     * maybe cast to IGameLivingEntity, IEnemy or IAlly depending on the entity
     * @param entity
     * @return IGameEntity or null if not a game entity
     */
    @Nullable
    public static IGameEntity getGameEntity(Entity entity) {
        if (entity == null)
            return null;

        if (entity instanceof Player)
            return GameManager.getGamePlayer((Player) entity);

        IMobConfig configEnemy = MobConfigManager.getConfigEntity(entity);
        DataContainer data = new DataContainer(entity);

        try {
            if (configEnemy == null || GameManager.getGame(data.getString("game")) == null)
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

    public static IGameLivingEntity getGameLivingEntity(Entity entity) {
        IGameEntity gameEntity = getGameEntity(entity);
        if (gameEntity instanceof IGameLivingEntity livingEntity)
            return livingEntity;
        return null;
    }
}
