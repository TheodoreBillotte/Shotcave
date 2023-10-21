package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;
import org.joml.Vector2i;

public class LeapEntityModule extends GameEntityUpdateModule {

    private final int cooldown;
    private final int range;
    private final Vector2i amount;
    private final MobConfig mobToSpawn;

    private final double spawnedHeight;
    private final double spawnedVelocity;

    private final double entityHeight;
    private final double entityVelocity;

    private final Vector spawnOffset;

    public LeapEntityModule(ConfigurationSection section) {
        super(section);

        this.cooldown = section.getInt("cooldown", 100);
        this.range = section.getInt("range", 5);
        this.mobToSpawn = MobConfigManager.getConfigEntity(section.getString("mob-id", "[mob-id]"));
        this.amount = ConfigUtils.getRange(section, "amount");

        this.spawnedHeight = section.getDouble("power.spawned.height", 2);
        this.spawnedVelocity = section.getDouble("power.spawned.velocity", 1.4);

        this.entityHeight = section.getDouble("power.entity.height", 2);
        this.entityVelocity = section.getDouble("power.entity.velocity", 1.4);

        this.spawnOffset = ConfigUtils.getVector(section.getConfigurationSection("spawn-offset"));

        if (mobToSpawn == null) {
            LoggerUtil.warning("LeapEntityModule: mob-id is not valid for " + section.getCurrentPath());
        }
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        event.getGameEntity().getDataContainer().setBoolean("can-leap", false);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        IDataContainer data = gameEntity.getDataContainer();
        if (gameEntity.getEntity().getTicksLived() % cooldown == 0)
            data.setBoolean("can-leap", true);

        if (mobToSpawn == null || !(gameEntity.getEntity() instanceof Mob mob) || mob.getTarget() == null ||
                !data.getBoolean("can-leap"))
            return;

        LivingEntity target = mob.getTarget();
        Entity entity = gameEntity.getEntity();
        Location location = entity.getLocation();
        if (target.getLocation().distance(mob.getLocation()) < range)
            return;

        data.setBoolean("can-leap", false);
        entity.setVelocity(target.getLocation().clone().add(0, entityHeight, 0).subtract(location).toVector().normalize().multiply(entityVelocity));

        int spiderToSpawn = GameMath.randint(amount);
        for (int i = 0; i < spiderToSpawn; i++) {
            Location spawnLoc = entity.getLocation().clone().add(spawnOffset);
            IGameEntity spider = mobToSpawn.spawn(spawnLoc, gameEntity.getGame(), false, mob, gameEntity.isImportant());
            Mob spiderMob = (Mob) spider.getEntity();
            spiderMob.setVelocity(target.getLocation().clone().add(0, spawnedHeight, 0).subtract(location).toVector().normalize().multiply(spawnedVelocity));
            spiderMob.setTarget(target);
        }
    }
}
