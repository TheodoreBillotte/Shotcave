package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2i;

public class DeathSpawnEntityModule extends GameEntityModule {
    private IMobConfig mobToSPawn;
    private Vector2i amountRange;
    private boolean isSpawnedImportant;

    public DeathSpawnEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mobToSPawn = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[NO ID]"));
        if (mobToSPawn == null) {
            LoggerUtil.warning("Mob id " + getSection().getString("mob-id") + " not found for DeathSpawnEntityModule");
        }
        this.amountRange = ConfigUtils.getRangeInt(getSection(), "amount");
        this.isSpawnedImportant = getSection().getBoolean("is-important", false);
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        if (mobToSPawn == null) return;

        GameMath math = new GameMath(event.getGame());
        int amount = math.randInt(amountRange);
        LivingEntity entity = event.getGameLivingEntity().getLivingEntity();
        boolean isImportant = event.getGameLivingEntity().isImportant();
        boolean isBoss = event.getGameLivingEntity().isBoss();

        for (int i = 0; i < amount; i++) {
            mobToSPawn.spawn(entity.getLocation(), event.getGame(), isBoss, entity, this.isSpawnedImportant);
        }
    }
}
