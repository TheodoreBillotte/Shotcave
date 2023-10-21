package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.joml.Vector2i;

public class SpawnEntityModule extends GameEntityUpdateModule {

    private final MobConfig mob;
    private final int cooldown;
    private final Vector2i amount;
    private final double spawnChance;

    public SpawnEntityModule(ConfigurationSection section) {
        super(section);

        this.mob = MobConfigManager.getConfigEntity(section.getString("mob-id", "[NO ID]"));
        this.cooldown = section.getInt("cooldown", 60);
        this.amount = ConfigUtils.getRange(section, "amount");
        this.spawnChance = section.getDouble("spawn-chance", 1);

        if (mob == null) {
            LoggerUtil.warning("Mob " + section.getString("mob-id") + " not found");
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (mob == null) return;
        if (gameEntity.getEntity().getTicksLived() % cooldown != 0) return;
        if (Math.random() > spawnChance) return;

        LivingEntity living = null;
        if (gameEntity.getEntity() instanceof LivingEntity livingEntity) {
            living = livingEntity;
        }

        int amount = GameMath.randint(this.amount);
        for (int i = 0; i < amount; i++) {
            mob.spawn(gameEntity.getEntity().getLocation(), gameEntity.getGame(), gameEntity.isBoss(), living, gameEntity.isImportant());
        }
    }
}
