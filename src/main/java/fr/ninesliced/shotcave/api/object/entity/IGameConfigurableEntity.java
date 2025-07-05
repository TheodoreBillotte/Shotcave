package fr.ninesliced.shotcave.api.object.entity;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

import java.util.List;

public interface IGameConfigurableEntity extends IGameEntity {

    String getName();
    String getId();
    String getPassengerId();

    IDataContainer getDataContainer();
    EntityType getEntityType();
    IMobConfig getMobConfig();
    Entity getEntity();
    IGame getGame();

    List<String> getElements();
    boolean hasElement(String element);

    boolean isHeadshottable();
    boolean isInvisible();
    boolean isEnemy();
    boolean isAlly();
    boolean isBoss();
    boolean isImportant();

    void remove();
}
