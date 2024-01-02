package fr.bytebroth.shotcave.api.object.entity.module;

import fr.bytebroth.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.bytebroth.shotcave.api.event.entities.living_entity.*;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;

public abstract class GameEntityModule extends GameEntityAction {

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
