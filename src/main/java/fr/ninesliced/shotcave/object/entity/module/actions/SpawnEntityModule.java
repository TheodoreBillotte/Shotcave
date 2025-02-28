package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.MobConfigResult;

public class SpawnEntityModule extends GameEntityUpdateModule {

    private MobConfigResult mobToSpawn;
    private IntResult amount;
    private BooleanResult isSpawnedImportant;

    public SpawnEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.mobToSpawn = section.getMobConfig("mob-id");
        this.amount = section.getInt("amount");
        this.isSpawnedImportant = section.getBoolean("is-important", false);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        IMobConfig mobToSpawn = this.mobToSpawn.get(variablesPackage);
        if (mobToSpawn == null || !(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;

        int amount = this.amount.get(variablesPackage);
        boolean isSpawnedImportant = this.isSpawnedImportant.get(variablesPackage);

        for (int i = 0; i < amount; i++) {
            mobToSpawn.spawn(livingEntity.getEntity().getLocation(), livingEntity.getGame(), livingEntity.isBoss(), livingEntity, isSpawnedImportant);
        }
    }
}
