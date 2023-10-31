package fr.theobosse.shotcave.api.objects.entities;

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
    boolean isAlly();
    boolean isBoss();
    boolean isAlive();
    boolean isImportant();

    void remove();
}
