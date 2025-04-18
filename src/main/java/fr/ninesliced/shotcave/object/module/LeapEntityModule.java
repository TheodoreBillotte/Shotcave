package fr.ninesliced.shotcave.object.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariableValue;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.*;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;

public class LeapEntityModule extends GameAction implements IUpdateModule {

    private IntResult cooldown;
    private IntResult range;
    private RangeResult amount;
    private MobConfigResult mobToSpawn;

    private DoubleResult spawnedHeight;
    private DoubleResult spawnedVelocity;

    private DoubleResult entityHeight;
    private DoubleResult entityVelocity;

    private VectorResult spawnOffset;

    public LeapEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.cooldown = section.getInt("cooldown", 100);
        this.range = section.getInt("range", 5);
        this.mobToSpawn = section.getMobConfig("mob-id", "[mob-id]");
        this.amount = section.getRange("amount");

        this.spawnedHeight = section.getDouble("power.spawned.height", 2);
        this.spawnedVelocity = section.getDouble("power.spawned.velocity", 1.4);

        this.entityHeight = section.getDouble("power.entity.height", 2);
        this.entityVelocity = section.getDouble("power.entity.velocity", 1.4);

        this.spawnOffset = section.getVector("spawn-offset");

        if (mobToSpawn == null) {
            LoggerUtil.warning("LeapEntityModule: mob-id is not valid for " + section.getConfigurationSection().getCurrentPath());
        }
    }

    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameEntitySpawnEvent))
            return;

        setCanLeap(object, true);
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof IGameConfigurableEntity gameEntity))
            return;

        if (gameEntity.getEntity().getTicksLived() % cooldown.get(variablesPackage) == 0)
            setCanLeap(object, true);

        if (mobToSpawn == null || !(gameEntity.getEntity() instanceof Mob mob) || mob.getTarget() == null || !canLeap(object))
            return;

        LivingEntity target = mob.getTarget();
        Entity entity = gameEntity.getEntity();
        Location location = entity.getLocation();
        if (target.getLocation().distance(mob.getLocation()) < range.get(variablesPackage))
            return;

        setCanLeap(object, false);
        entity.setVelocity(target.getLocation().clone()
                .add(0, entityHeight.get(variablesPackage), 0)
                .subtract(location).toVector().normalize().multiply(entityVelocity.get(variablesPackage)));

        GameMath math = new GameMath(event.getGame());
        int spiderToSpawn = math.randInt(amount.get(variablesPackage));
        for (int i = 0; i < spiderToSpawn; i++) {
            Location spawnLoc = entity.getLocation().clone().add(spawnOffset.get(variablesPackage));
            IGameConfigurableEntity spider = mobToSpawn.get(variablesPackage).spawn(spawnLoc, event.getGame(), false, gameEntity, gameEntity.isImportant());
            Mob spiderMob = (Mob) spider.getEntity();
            spiderMob.setVelocity(target.getLocation().clone().add(0, spawnedHeight.get(variablesPackage), 0).subtract(location).toVector().normalize().multiply(spawnedVelocity.get(variablesPackage)));
            spiderMob.setTarget(target);
        }
    }

    private boolean canLeap(IModularObject object) {
        VariableValue value = object.getContextVariables().getValue("can-leap");
        if (value == null)
            return false;

        return value.getString().equalsIgnoreCase("true");
    }

    private void setCanLeap(IModularObject object, boolean canLeap) {
        object.getContextVariables().setString("can-leap", canLeap ? "true" : "false");
    }
}
