package fr.theobosse.shotcave.api.object.entity;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.IDataContainer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public interface IGameConfigurableEntity extends IGameEntity {

    String getName();
    String getId();
    String getPassengerId();

    IDataContainer getDataContainer();
    EntityType getEntityType();
    IMobConfig getMobConfig();
    Entity getEntity();
    IGame getGame();

    boolean isHeadshottable();
    boolean isInvisible();
    boolean isEnemy();
    boolean isAlly();
    boolean isBoss();
    boolean isImportant();

    void remove();
}
