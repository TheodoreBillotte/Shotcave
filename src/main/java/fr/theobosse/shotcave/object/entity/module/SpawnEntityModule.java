package fr.theobosse.shotcave.object.entity.module;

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
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class SpawnEntityModule extends GameEntityUpdateModule {

    private IMobConfig mobToSpawn;
    private Vector2i amount;
    private boolean isSpawnedImportant;

    public SpawnEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.mobToSpawn = MobConfigManager.getMobConfigStatic(section.getString("mob-id", "[NO ID]"));
        this.amount = ConfigUtils.getRangeInt(section, "amount");
        this.isSpawnedImportant = section.getBoolean("is-important", false);

        if (mobToSpawn == null) {
            LoggerUtil.warning("Mob " + section.getString("mob-id") + " not found");
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (mobToSpawn == null || !(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;

        GameMath math = new GameMath(livingEntity.getGame());
        int amount = math.randInt(this.amount);
        for (int i = 0; i < amount; i++) {
            mobToSpawn.spawn(livingEntity.getEntity().getLocation(), livingEntity.getGame(), livingEntity.isBoss(), livingEntity, this.isSpawnedImportant);
        }
    }
}
