package fr.theobosse.shotcave.api.object.entity;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.variables.ContextVariables;
import fr.theobosse.shotcave.api.object.IGameObject;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public interface IGameEntity {

    EntityType getEntityType();
    Entity getEntity();
    IGame getGame();
    IDataContainer getDataContainer();
    ContextVariables getContextVariables();

    boolean isBoss();
    boolean isAlive();
    boolean isDead();
    boolean isImportant();
    void remove();

    void setBoss(boolean boss);
    void setImportant(boolean important);
    void setEntityVariables(ContextVariables contextVariables, String id);

}
