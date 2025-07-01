package fr.ninesliced.shotcave.object.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameAlly;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.object.Explosion;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariableValue;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.DoubleResult;
import fr.ninesliced.shotcave.variables.types.GameEffectParameterListResult;
import org.bukkit.entity.Entity;

import java.util.List;

public class ExplosiveEntityModule extends GameAction implements IUpdateModule {
    private DoubleResult explosionRange;
    private DoubleResult explosionDamage;
    private BooleanResult chainReaction;
    private DoubleResult activateRadius;
    private GameEffectParameterListResult effects;

    public ExplosiveEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.explosionRange = section.getDouble("range", 5.0);
        this.explosionDamage = section.getDouble("damage", 15.0);
        this.chainReaction = section.getBoolean("chain-reaction", false);
        this.activateRadius = section.getDouble("activate-radius", 0.0);
        this.effects = section.getGameEffectParameterList("effects");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (event instanceof GameLivingEntityDeathEvent)
            onDeath((GameLivingEntityDeathEvent) event, variablesPackage, object);
        else if (event instanceof GameEntitySpawnEvent)
            onSpawn((GameEntitySpawnEvent) event, object);
        else if (event instanceof GameLivingEntityDamagedEvent)
            onDamaged((GameLivingEntityDamagedEvent) event, variablesPackage, object);
    }

    public void onSpawn(GameEntitySpawnEvent event, IModularObject object) {
        setExploded(object, false);
    }

    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (hasExploded(object) || !event.getGameEntity().isAlive() || event.getGameEntity().getEntity().isDead())
            return;

        setExploded(object, true);
        Explosion explosion = new Explosion(
                event.getGame(),
                event.getGameEntity(),
                this.explosionRange.get(variablesPackage),
                this.explosionDamage.get(variablesPackage),
                true,
                this.effects.get(variablesPackage));
        explosion.spawn();
    }

    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameLivingEntity gameLivingEntity = event.getGameLivingEntity();
        if (gameLivingEntity == null)
            return;
        boolean cannotExplode = gameLivingEntity.getEntity().isDead() || gameLivingEntity.getHealth() <= 0 ||
                !gameLivingEntity.isAlive() || hasExploded(object);
        if (!chainReaction.get(variablesPackage) || !event.getReason().equals(DamageReason.EXPLOSION) || cannotExplode)
            return;

        event.getGameLivingEntity().kill(event.getGamePlayerDamager(), event.getReason());
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variables, IModularObject object) {
        if (activateRadius.get(variables) == 0.0 || !(object instanceof IGameEntity gameEntity))
            return;

        Entity entity = gameEntity.getEntity();
        if (entity.getTicksLived() % 20 != 0 || (!(object instanceof IGameLivingEntity gameLivingEntity)))
            return;

        List<IGameAlly> ally = GameUtil.getNearbyAllies(entity.getLocation(), explosionRange.get(variables));
        if (ally.isEmpty())
            return;

        gameLivingEntity.kill(null, DamageReason.EXPLOSION);
    }

    private boolean hasExploded(IModularObject object) {
        VariableValue value = object.getContextVariables().getValue("has-exploded");
        if (value == null)
            return false;

        return value.getString().equalsIgnoreCase("true");
    }

    private boolean setExploded(IModularObject object, boolean exploded) {
        VariableValue value = object.getContextVariables().getValue("has-exploded");
        if (value == null)
            return false;

        object.getContextVariables().setString("has-exploded", exploded ? "true" : "false");
        return true;
    }
}
