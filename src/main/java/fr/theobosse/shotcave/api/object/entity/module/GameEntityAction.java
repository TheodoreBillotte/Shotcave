package fr.theobosse.shotcave.api.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public abstract class GameEntityAction {

    private final ConfigurationContext section;

    public GameEntityAction(ConfigurationContext section) {
        this.section = section;
    }

    //////////////////////////////
    //     ABSTRACT METHODS     //
    /////////////////////////////

    abstract public void onLoad();
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {}

    ///////////////////////////
    //     GETTER/SETTER     //
    ///////////////////////////

    public Entity getSpawnedEntity(EntityType type, Location location) { return null; }
    public ConfigurationContext getSection() {
        return section;
    }

}
