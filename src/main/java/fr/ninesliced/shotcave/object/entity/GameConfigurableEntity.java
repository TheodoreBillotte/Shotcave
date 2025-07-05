package fr.ninesliced.shotcave.object.entity;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.exception.NotAGameConfigurableEntityException;
import fr.ninesliced.shotcave.exception.NotAGameEntityException;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import org.bukkit.entity.Entity;

import java.util.List;

public class GameConfigurableEntity extends GameEntity implements IGameConfigurableEntity {

    protected final IMobConfig mobConfig;

    public GameConfigurableEntity(Entity entity) throws NotAGameConfigurableEntityException, NotAGameEntityException {
        super(entity);
        this.mobConfig = MobConfigManager.getInstance().getMobConfig(entity);

        if (this.mobConfig == null)
            throw new NotAGameConfigurableEntityException("GameConfigurableEntity is null for entity " + entity.getName() + " (" + entity.getType() + ")");
    }

    public GameConfigurableEntity(Entity entity, IGame game) throws NotAGameConfigurableEntityException, NotAGameEntityException {
        super(entity, game);
        this.mobConfig = MobConfigManager.getInstance().getMobConfig(entity);

        if (this.mobConfig == null)
            throw new NotAGameConfigurableEntityException("GameConfigurableEntity is null for entity " + entity.getName() + " (" + entity.getType() + ")");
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
    public boolean isHeadshottable() {
        return mobConfig.isHeadshottable();
    }

    @Override
    public boolean isInvisible() {
        return mobConfig.isInvisible();
    }

    @Override
    public boolean isEnemy() {
        return mobConfig.isEnemy();
    }

    @Override
    public IMobConfig getMobConfig() {
        return mobConfig;
    }

    @Override
    public List<String> getElements() {
        return mobConfig.getElements();
    }

    @Override
    public boolean hasElement(String element) {
        return mobConfig.getElements().contains(element);
    }

    @Override
    public boolean isAlly() {
        return !isEnemy();
    }
}
