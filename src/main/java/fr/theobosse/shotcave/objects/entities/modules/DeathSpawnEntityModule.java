package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.manager.MobConfigManager;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2i;

public class DeathSpawnEntityModule extends GameEntityModule {
    private IMobConfig mobToSPawn;
    private Vector2i amountRange;

    public DeathSpawnEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.mobToSPawn = MobConfigManager.getConfigEntityStatic(getSection().getString("mob-id", "[NO ID]"));
        if (mobToSPawn == null) {
            LoggerUtil.warning("Mob id " + getSection().getString("mob-id") + " not found for DeathSpawnEntityModule");
        }
        this.amountRange = ConfigUtils.getRange(getSection(), "amount");
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        if (mobToSPawn == null) return;

        GameMath math = new GameMath(event.getGame());
        int amount = math.randint(amountRange);
        LivingEntity entity = event.getGameLivingEntity().getLivingEntity();
        boolean isImportant = event.getGameLivingEntity().isImportant();
        boolean isBoss = event.getGameLivingEntity().isBoss();

        for (int i = 0; i < amount; i++) {
            mobToSPawn.spawn(entity.getLocation(), event.getGame(), isBoss, entity, isImportant);
        }
    }
}
