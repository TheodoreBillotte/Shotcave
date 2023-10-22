package fr.theobosse.shotcave.objects.entities;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.IMobConfig;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.manager.DataContainer;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.tools.GameManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class GameEntity implements IGameEntity {

    protected final IMobConfig mobConfig;
    protected final Entity entity;
    protected final DataContainer data;
    protected final IGame game;

    public GameEntity(Entity entity) throws NotAGameEntityException {
        this.mobConfig = MobConfigManager.getConfigEntity(entity);
        this.data = new DataContainer(entity);
        this.entity = entity;
        this.game = GameManager.getGame(data.getString("game"));

        if (this.mobConfig == null)
            throw new NotAGameEntityException("ConfigEntity is null for entity " + entity.getName() + " (" + entity.getType() + ")");
        if (getGame() == null)
            throw new NotAGameEntityException("Game is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");
    }

    public GameEntity(Entity entity, IGame game) throws NotAGameEntityException {
        this.mobConfig = MobConfigManager.getConfigEntity(entity);
        this.data = new DataContainer(entity);
        this.entity = entity;
        this.game = game;

        if (this.mobConfig == null)
            throw new NotAGameEntityException("ConfigEntity is null for entity " + entity.getName() + " (" + entity.getType() + ")");
        if (game == null)
            throw new NotAGameEntityException("Game is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");
    }
    @Override
    public String getName() {
        return mobConfig.getName();
    }

    @Override
    public String getId() {
        return mobConfig.getId();
    }

    @Override
    public String getPassengerId() {
        return mobConfig.getPassengerId();
    }

    @Override
    public EntityType getEntityType() {
        return entity.getType();
    }

    @Override
    public boolean isHeadshottable() {
        return mobConfig.isHeadshottable();
    }

    @Override
    public boolean isInvisible() {
        return mobConfig.isInvisible();
    }

    @Override
    public Entity getEntity() {
        return entity;
    }

    @Override
    public IGame getGame() {
        return game;
    }

    @Override
    public boolean isEnemy() {
        return data.getBoolean("is-enemy");
    }

    @Override
    public boolean isBoss() {
        return data.getBoolean("is-boss");
    }

    @Override
    public boolean isAlive() {
        return data.containsBoolean("is-alive") && data.getBoolean("is-alive");
    }

    @Override
    public boolean isImportant() {
        return data.containsBoolean("is-important") && data.getBoolean("is-important");
    }

    @Override
    public void remove() {
        entity.remove();
        game.getEntities().removeIf(e -> e == null || e.isDead() || e.getUniqueId().equals(entity.getUniqueId()));
        if (isBoss())
            game.setBoss(null);
        if (isImportant())
            game.subRemainingMobs(1);
    }

    @Override
    public IMobConfig getMobConfig() {
        return mobConfig;
    }

    @Override
    public IDataContainer getDataContainer() {
        return data;
    }

    @Override
    public boolean isAlly() {
        return (entity instanceof Player || !isEnemy());
    }

    @Override
    public boolean isAlly(Entity entity) {
        if (entity instanceof Player)
            return true;
        DataContainer data = new DataContainer(entity);
        return data.containsBoolean("is-ally") && data.getBoolean("is-ally");
    }
}
