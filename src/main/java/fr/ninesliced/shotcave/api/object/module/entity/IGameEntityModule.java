package fr.ninesliced.shotcave.api.object.module.entity;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.*;
import fr.ninesliced.shotcave.api.object.module.IGameAction;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public interface IGameEntityModule extends IGameEntityAction {
    void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage);
    void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage);
    void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage);
    void onTargetChanged(GameLivingEntityChangeTargetEvent event, VariablesPackage variablesPackage);
    void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event, VariablesPackage variablesPackage);
    void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event, VariablesPackage variablesPackage);
}
