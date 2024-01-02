package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.entity.IMobConfig;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.BooleanResult;
import fr.bytebroth.shotcave.variables.types.IntResult;
import fr.bytebroth.shotcave.variables.types.MobConfigResult;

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
