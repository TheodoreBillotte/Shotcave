package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public interface IGameEntity {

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
    boolean isBoss();
    boolean isAlive();
    boolean isImportant();


    /*
     *   If true, the entity will be an Enemy
     *   If false, the entity will be an Ally
     */
    boolean isAlly();
    boolean isAlly(Entity entity);

    void remove();
}
