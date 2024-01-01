package fr.theobosse.shotcave.object.entity;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.exception.NotAGameEntityException;
import fr.theobosse.shotcave.manager.GameManager;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.variables.ContextVariables;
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
        this.game = GameManager.getGameStatic(data.getString("game"));

        if (game == null)
            throw new NotAGameEntityException("Game is not defined for entity " + entity.getName() + " (" + entity.getType() + ")");

        contextVariables = new ContextVariables();
        setEntityVariables(contextVariables, "entity");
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
        setEntityVariables(contextVariables, "entity");
    }

    public void setEntityVariables(ContextVariables contextVariables, String id) {
        contextVariables.setValue(id + "_type", entity.getType().name());
        contextVariables.setValue(id + "_uuid", entity.getUniqueId().toString());
        contextVariables.setValue(id + "_id", data.getString("id"));
        contextVariables.setValue(id + "_game", data.getString("game"));

        contextVariables.setValue(id + "_boss", () -> String.valueOf(isBoss()));
        contextVariables.setValue(id + "_important", () -> String.valueOf(isImportant()));
        contextVariables.setValue(id + "_name", entity::getName);
        contextVariables.setValue(id + "_alive", () -> String.valueOf(isAlive()));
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

    public ContextVariables getContextVariables() {
        return contextVariables;
    }
}
