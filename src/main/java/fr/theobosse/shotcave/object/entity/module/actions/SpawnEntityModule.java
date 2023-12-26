package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.BooleanResult;
import fr.theobosse.shotcave.variables.types.IntResult;
import fr.theobosse.shotcave.variables.types.MobConfigResult;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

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
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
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
