package fr.ninesliced.shotcave.api.object.entity;

import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public interface IGameEntity extends IModularObject {

    EntityType getEntityType();
    Entity getEntity();
    IDataContainer getDataContainer();

    boolean isBoss();
    boolean isAlive();
    boolean isDead();
    boolean isImportant();
    void remove();

    void setBoss(boolean boss);
    void setImportant(boolean important);

}
