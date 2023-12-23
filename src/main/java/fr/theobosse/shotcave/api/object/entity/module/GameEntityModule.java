package fr.theobosse.shotcave.api.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public abstract class GameEntityModule {

    private final ConfigurationContext section;

    public GameEntityModule(ConfigurationContext section) {
        this.section = section;
    }

      ///////////////////////////
     //     ENTITY EVENTS     //
    ///////////////////////////
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {}
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {}
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {}
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage) {}
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage) {}
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage) {}

      ///////////////////////////
     //     GETTER/SETTER     //
    ///////////////////////////

    public Entity getSpawnedEntity(EntityType type, Location location) { return null; }

    public ConfigurationContext getSection() {
        return section;
    }

       //////////////////////////////
     //     ABSTRACT METHODS     //
    /////////////////////////////

    abstract public void onLoad();
}
