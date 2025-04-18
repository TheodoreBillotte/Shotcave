package fr.ninesliced.shotcave.object.module;

import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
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
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.object.Explosion;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariableValue;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.List;

public class ExplosiveEntityModule extends GameAction implements IUpdateModule {
    private double explosionRange;
    private double explosionDamage;
    private boolean chainReaction;
    private double activateRadius;
    private ArrayList<GameEffectParameters> effects;

    public ExplosiveEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.explosionRange = section.getDouble("range", 5.0);
        this.explosionDamage = section.getDouble("damage", 15.0);
        this.chainReaction = section.getBoolean("chain-reaction", false);
        this.activateRadius = section.getDouble("activate-radius", 0.0);
        if (section.contains("effects"))
            this.effects = ChemistryManager.getInstance().buildEffectParameterList(section.getConfigurationSection("effects"));
        else
            this.effects = new ArrayList<>();
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (event instanceof GameLivingEntityDeathEvent)
            onDeath((GameLivingEntityDeathEvent) event, object);
        else if (event instanceof GameEntitySpawnEvent)
            onSpawn((GameEntitySpawnEvent) event, object);
        else if (event instanceof GameLivingEntityDamagedEvent)
            onDamaged((GameLivingEntityDamagedEvent) event, object);
    }

    public void onSpawn(GameEntitySpawnEvent event, IModularObject object) {
        setExploded(object, false);
    }

    public void onDeath(GameLivingEntityDeathEvent event, IModularObject object) {
        if (hasExploded(object) || !event.getGameEntity().isAlive() || event.getGameEntity().getEntity().isDead())
            return;

        setExploded(object, true);
        Explosion explosion = new Explosion(event.getGame(), event.getGameEntity(), explosionRange, explosionDamage, true, this.effects);
        explosion.spawn();
    }

    public void onDamaged(GameLivingEntityDamagedEvent event, IModularObject object) {
        IGameLivingEntity gameLivingEntity = event.getGameLivingEntity();
        if (gameLivingEntity == null)
            return;
        boolean cannotExplode = gameLivingEntity.getEntity().isDead() || gameLivingEntity.getHealth() <= 0 ||
                !gameLivingEntity.isAlive() || hasExploded(object);
        if (!chainReaction || !event.getReason().equals(DamageReason.EXPLOSION) || cannotExplode)
            return;

        event.getGameLivingEntity().kill(event.getGamePlayerDamager(), event.getReason());
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variables, IModularObject object) {
        if (activateRadius == 0.0 || !(object instanceof IGameEntity gameEntity))
            return;

        Entity entity = gameEntity.getEntity();
        if (entity.getTicksLived() % 20 != 0 || (!(object instanceof IGameLivingEntity gameLivingEntity)))
            return;

        List<IGameAlly> ally = GameUtil.getNearbyAllies(entity.getLocation(), explosionRange);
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
