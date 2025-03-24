package fr.ninesliced.shotcave.api.object.entity.module.player;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.player.GamePlayerEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityAction;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

public abstract class GamePlayerAction extends GameEntityAction {

    public GamePlayerAction(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (event instanceof GamePlayerEvent gamePlayerEvent)
            action(gamePlayerEvent, variablesPackage);
    }

    public void action(GamePlayerEvent event, VariablesPackage variablesPackage) {}

    @Override
    public Entity getSpawnedEntity(String entityType, Location location) {
        throw new UnsupportedOperationException("getSpawnedEntity is not supported in GamePlayerAction");
    }
}
