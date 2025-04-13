package fr.ninesliced.shotcave.api.object.module.entity;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GameEntityModule extends GameEntityAction implements IGameEntityModule {

    public GameEntityModule(ConfigurationContext section) {
        super(section);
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
}
