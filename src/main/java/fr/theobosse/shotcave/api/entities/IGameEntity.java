package fr.theobosse.shotcave.api.entities;

import org.bukkit.entity.EntityType;

public interface IGameEntity {

    String getName();
    String getId();
    String getPassengerId();
    EntityType getEntityType();

    boolean isHeadshottable();
    boolean isInvisible();

}
