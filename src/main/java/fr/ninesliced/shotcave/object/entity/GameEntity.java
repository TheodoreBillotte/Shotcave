package fr.ninesliced.shotcave.object.entity;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.exception.NotAGameEntityException;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public class GameEntity implements IGameEntity {
    protected final Entity entity;
    protected final DataContainer data;
    protected final IGame game;

    protected boolean isBoss = false;
    protected boolean isImportant = false;
    protected boolean isAlive = true;

    protected final ContextVariables contextVariables;

    public GameEntity(Entity entity) throws NotAGameEntityException {
        if (entity == null)
            throw new NotAGameEntityException("Entity is null");

        this.entity = entity;
        this.data = new DataContainer(entity);
        this.game = GameManager.getInstance().getGame(data.getString("game"));

        if (game == null)
            throw new NotAGameEntityException("Game is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");

        contextVariables = new ContextVariables();
        this.setVariables(contextVariables, "entity");
    }

    public GameEntity(Entity entity, IGame game) throws NotAGameEntityException {
        if (entity == null)
            throw new NotAGameEntityException("Entity is null");

        this.entity = entity;
        this.data = new DataContainer(entity);
        this.game = game;

        if (game == null)
            throw new NotAGameEntityException("Game is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");

        contextVariables = new ContextVariables();
        this.setVariables(contextVariables, "entity");
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        contextVariables.setString(id + "_type", () -> entity.getType().name(), null);
        contextVariables.setString(id + "_uuid", () -> entity.getUniqueId().toString(), null);
        contextVariables.setString(id + "_id", () -> data.getString("id"), null);
        contextVariables.setString(id + "_game", () -> data.getString("game"), null);

        contextVariables.setBoolean(id + "_boss", this::isBoss, this::setBoss);
        contextVariables.setBoolean(id + "_important", this::isImportant, this::setImportant);
        contextVariables.setString(id + "_name", entity::getName, null);
        contextVariables.setBoolean(id + "_alive", this::isAlive, null);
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
            if (e != null && e.getEntity().getUniqueId().equals(entity.getUniqueId()))
                game.removeEntity(e);
        });

        if (isBoss() && this instanceof IGameLivingEntity)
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

    public ContextVariables getContextVariables() {
        return contextVariables;
    }
}
