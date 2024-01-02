package fr.bytebroth.shotcave.manager;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.manager.IEntityManager;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.entity.IMobConfig;
import fr.bytebroth.shotcave.exception.NotAGameEntityException;
import fr.bytebroth.shotcave.object.entity.GameAlly;
import fr.bytebroth.shotcave.object.entity.GameConfigurableEntity;
import fr.bytebroth.shotcave.object.entity.GameEnemy;
import fr.bytebroth.shotcave.object.entity.GameEntity;
import fr.bytebroth.shotcave.tool.DataContainer;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import jline.internal.Nullable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class EntityManager implements IEntityManager {

    /**
     * Get a game entity from a minecraft entity
     * maybe cast to IGameLivingEntity, IEnemy or IAlly depending on the entity
     * @param entity the entity
     * @return IGameEntity or null if not a game entity
     */
    @Nullable
    public static IGameEntity getGameEntityStatic(Entity entity) {
        if (entity == null || entity.getType().equals(EntityType.ARMOR_STAND))
            return null;

        if (entity instanceof Player)
            return GameManager.getGamePlayerStatic((Player) entity);

        IMobConfig configEnemy = MobConfigManager.getMobConfigStatic(entity);
        if (configEnemy == null) {
            try {
                return new GameEntity(entity);
            } catch (NotAGameEntityException e) {
                LoggerUtil.warning(e.getMessage());
                return null;
            }
        }

        DataContainer data = new DataContainer(entity);

        try {
            if (GameManager.getGameStatic(data.getString("game")) == null)
                return null;
            if (configEnemy.getMaxHealth() != -1 && entity instanceof LivingEntity)
                if (configEnemy.isEnemy())
                    return new GameEnemy(entity);
                else
                    return new GameAlly(entity);
            else
                return new GameConfigurableEntity(entity);
        } catch (NotAGameEntityException e) {
            LoggerUtil.warning(e.getMessage());
            return null;
        }
    }

    /**
     * Get a game entity from a minecraft entity
     * maybe cast to IGameLivingEntity, IEnemy or IAlly depending on the entity
     * @param entity the entity
     * @param game the game the entity is in
     * @return IGameEntity or null if not a game entity
     */
    @Nullable
    public static IGameEntity getGameEntityStatic(Entity entity, IGame game) {
        if (entity == null || entity.getType().equals(EntityType.ARMOR_STAND))
            return null;

        if (entity instanceof Player)
            return GameManager.getGamePlayerStatic((Player) entity);

        IMobConfig configEnemy = MobConfigManager.getMobConfigStatic(entity);
        if (configEnemy == null) {
            try {
                return new GameEntity(entity, game);
            } catch (NotAGameEntityException e) {
                LoggerUtil.warning(e.getMessage());
                return null;
            }
        }

        try {
            if (configEnemy.getMaxHealth() != -1 && entity instanceof LivingEntity)
                if (configEnemy.isEnemy())
                    return new GameEnemy(entity, game);
                else
                    return new GameAlly(entity, game);
            else
                return new GameConfigurableEntity(entity, game);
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
