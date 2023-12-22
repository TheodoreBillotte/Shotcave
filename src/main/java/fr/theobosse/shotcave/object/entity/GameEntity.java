package fr.theobosse.shotcave.object.entity;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.exception.NotAGameEntityException;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.DataContainer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public class GameEntity implements IGameEntity {

    protected final Entity entity;
    protected final DataContainer data;
    protected final IGame game;

    protected boolean isBoss = false;
    protected boolean isImportant = false;
    protected boolean isAlive = true;

    public GameEntity(Entity entity) throws NotAGameEntityException {
        this.entity = entity;
        if (entity == null)
            throw new NotAGameEntityException("Entity is null");
        this.data = new DataContainer(entity);
        this.game = ShotcaveGameManager.getGameStatic(data.getString("game"));

        if (game == null)
            throw new NotAGameEntityException("Game is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");
    }

    public GameEntity(Entity entity, IGame game) throws NotAGameEntityException {
        this.entity = entity;
        if (entity == null)
            throw new NotAGameEntityException("Entity is null");
        this.data = new DataContainer(entity);
        this.game = game;

        if (game == null)
            throw new NotAGameEntityException("Game is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");
    }

    @Override
    public boolean isBoss() {
        return isBoss;
    }

    @Override
    public boolean isAlive() {
        return !entity.isDead() && isAlive;
    }

    @Override
    public boolean isDead() {
        return !isAlive();
    }

    @Override
    public boolean isImportant() {
        return isImportant;
    }

    @Override
    public void remove() {
        entity.remove();
        game.getEntities().forEach(e -> {
            if (e == null || e.getEntity().isDead() || e.getEntity().getUniqueId().equals(entity.getUniqueId()))
                game.removeEntity(e);
        });

        if (isBoss())
            game.removeBoss((IGameLivingEntity) this);

        if (isImportant())
            game.subRemainingMobs(1);
    }

    @Override
    public EntityType getEntityType() {
        return entity.getType();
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
    public IDataContainer getDataContainer() {
        return data;
    }

    public void setImportant(boolean important) {
        isImportant = important;
    }

    public void setBoss(boolean boss) {
        isBoss = boss;
    }

    public void setAlive(boolean alive) {
        isAlive = alive;
    }
}
