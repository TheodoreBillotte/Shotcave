package fr.theobosse.shotcave.api.entities;

import fr.theobosse.shotcave.api.game.IGame;
import org.bukkit.entity.EntityType;

public interface IGameEntity {

    String getName();
    String getId();
    String getPassengerId();

    EntityType getEntityType();
    IGame getGame();

    boolean isHeadshottable();
    boolean isInvisible();

}
