package fr.ninesliced.shotcave.api.object.module.entity;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

public abstract class GameEntityAction extends GameAction implements IGameEntityAction {
    public GameEntityAction(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage) {
        if (event instanceof GameEntityEvent gameEntityEvent)
            action(gameEntityEvent, variablesPackage);
    }

    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {}

    /*
    * Get the entity that will be spawned by the module
    */
    public Entity getSpawnedEntity(String entityType, Location location) { return null; }
}
