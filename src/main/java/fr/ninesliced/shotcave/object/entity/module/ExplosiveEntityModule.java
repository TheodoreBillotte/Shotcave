package fr.ninesliced.shotcave.object.entity.module;

import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameAlly;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.object.Explosion;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

import java.util.ArrayList;

public class ExplosiveEntityModule extends GameEntityUpdateModule {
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
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (activateRadius == 0.0)
            return;
        IGameEntity gameEntity = event.getGameEntity();
        Entity entity = gameEntity.getEntity();
        if (entity.getTicksLived() % 20 != 0 || (!(event instanceof IGameLivingEntity gameLivingEntity)))
            return;

        IGameAlly ally = GameUtil.getNearestAttackableAlly(entity, explosionRange);
        if (ally == null)
            return;

        gameLivingEntity.kill(null, DamageReason.EXPLOSION);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        data.setBoolean("has-exploded", false);
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event, VariablesPackage variablesPackage) {
        IDataContainer container = event.getGameEntity().getDataContainer();
        if (container.getBoolean("has-exploded") || !event.getGameEntity().isAlive() || event.getGameEntity().getEntity().isDead())
            return;

        container.setBoolean("has-exploded", true);
        Explosion explosion = new Explosion(event.getGame(), event.getGameEntity(), explosionRange, explosionDamage, true, this.effects);
        explosion.spawn();
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage) {
        IDataContainer container = event.getGameEntity().getDataContainer();
        IGameLivingEntity gameLivingEntity = event.getGameLivingEntity();
        if (gameLivingEntity == null)
            return;
        boolean cannotExplode = gameLivingEntity.getEntity().isDead() || gameLivingEntity.getHealth() <= 0 ||
                !gameLivingEntity.isAlive() || container.getBoolean("has-exploded");
        if (!chainReaction || !event.getReason().equals(DamageReason.EXPLOSION) || cannotExplode)
            return;

        event.getGameLivingEntity().kill(event.getGamePlayerDamager(), event.getReason());
    }
}
