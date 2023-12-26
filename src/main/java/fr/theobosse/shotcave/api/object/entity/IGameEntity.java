package fr.theobosse.shotcave.api.object.entity;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.IGameObject;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public interface IGameEntity {

    boolean isBoss();
    boolean isAlive();
    boolean isDead();
    boolean isImportant();
    void remove();
    EntityType getEntityType();
    Entity getEntity();
    IGame getGame();
    IDataContainer getDataContainer();

    void setBoss(boolean boss);
    void setImportant(boolean important);

}
