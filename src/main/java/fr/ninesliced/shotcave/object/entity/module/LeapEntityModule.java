package fr.ninesliced.shotcave.object.entity.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;
import org.joml.Vector2i;

public class LeapEntityModule extends GameEntityUpdateModule {

    private int cooldown;
    private int range;
    private Vector2i amount;
    private IMobConfig mobToSpawn;

    private double spawnedHeight;
    private double spawnedVelocity;

    private double entityHeight;
    private double entityVelocity;

    private Vector spawnOffset;

    public LeapEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.cooldown = section.getInt("cooldown", 100);
        this.range = section.getInt("range", 5);
        this.mobToSpawn = MobConfigManager.getInstance().getMobConfig(section.getString("mob-id", "[mob-id]"));
        this.amount = ConfigUtils.getRangeInt(section, "amount");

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
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        event.getGameEntity().getDataContainer().setBoolean("can-leap", false);
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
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

        GameMath math = new GameMath(event.getGame());
        int spiderToSpawn = math.randInt(amount);
        for (int i = 0; i < spiderToSpawn; i++) {
            Location spawnLoc = entity.getLocation().clone().add(spawnOffset);
            IGameConfigurableEntity spider = mobToSpawn.spawn(spawnLoc, event.getGame(), false, gameEntity, gameEntity.isImportant());
            Mob spiderMob = (Mob) spider.getEntity();
            spiderMob.setVelocity(target.getLocation().clone().add(0, spawnedHeight, 0).subtract(location).toVector().normalize().multiply(spawnedVelocity));
            spiderMob.setTarget(target);
        }
    }
}
