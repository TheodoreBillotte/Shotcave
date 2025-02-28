package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameAlly;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.MobConfigResult;

public class SpawnAtPlayerEntityModule extends GameEntityUpdateModule {
    private MobConfigResult mob;
    private IntResult amount;
    private IntResult range;
    private BooleanResult isSpawnedImportant;

    public SpawnAtPlayerEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.mob = section.getMobConfig("mob-id", null);
        this.amount = section.getInt("amount");
        this.range = section.getInt("range", 15);
        this.isSpawnedImportant = section.getBoolean("is-important", false);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        IMobConfig mob = this.mob.get(variablesPackage);
        if (mob == null)
            return;

        IGameEntity gameEntity = event.getGameEntity();
        IGameAlly nearbyAlly = GameUtil.getNearestAttackableAlly(gameEntity.getEntity(), range.get(variablesPackage));
        if (nearbyAlly == null) return;

        int amount = this.amount.get(variablesPackage);
        boolean isSpawnedImportant = this.isSpawnedImportant.get(variablesPackage);

        for (int i = 0; i < amount; i++) {
            mob.spawn(nearbyAlly.getEntity().getLocation(), gameEntity.getGame(), gameEntity.isBoss(), null, isSpawnedImportant);
        }
    }
}
