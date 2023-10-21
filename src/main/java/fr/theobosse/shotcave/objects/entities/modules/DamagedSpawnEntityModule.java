package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

public class DamagedSpawnEntityModule extends GameEntityModule {
    private final MobConfig mob;
    private final double spawnChance;
    private final Vector2i amount;

    public DamagedSpawnEntityModule(ConfigurationSection section) {
        super(section);

        this.mob = MobConfigManager.getConfigEntity(section.getString("mob-id", "[NO  ID]"));
        this.spawnChance = section.getDouble("spawn-chance", 1);
        this.amount = ConfigUtils.getRange(section, "amount");
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        if (event.getGameLivingEntity().getGame().getRandom().nextDouble() > spawnChance) return;
        int spawnAmount = GameMath.randint(amount);

        IGameLivingEntity gameEntity = event.getGameLivingEntity();

        for (int i = 0; i < spawnAmount; i++) {
            mob.spawn(
                    gameEntity.getLivingEntity().getLocation(),
                    gameEntity.getGame(),
                    gameEntity.isBoss(),
                    gameEntity.getLivingEntity(),
                    gameEntity.isImportant()
            );
        }
    }
}
