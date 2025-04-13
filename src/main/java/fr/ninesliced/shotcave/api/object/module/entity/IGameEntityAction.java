package fr.ninesliced.shotcave.api.object.module.entity;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.IGameAction;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

public interface IGameEntityAction extends IGameAction {

    void action(GameEvent event, VariablesPackage variablesPackage);

    void action(GameEntityEvent event, VariablesPackage variablesPackage);

    /*
     * Get the entity that will be spawned by the module
     */
    Entity getSpawnedEntity(String entityType, Location location);
}
