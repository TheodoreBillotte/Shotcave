package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.IGameAlly;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.manager.ChemistryManager;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.object.Explosion;
import fr.theobosse.shotcave.tool.EntityUtil;
import fr.theobosse.shotcave.tool.GameUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

import java.util.ArrayList;

public class ExplosiveEntityModule extends GameEntityUpdateModule {
    private double explosionRange;
    private double explosionDamage;
    private boolean chainReaction;
    private double activateRadius;
    private ArrayList<GameEffectParameters> effects;

    public ExplosiveEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.explosionRange = getSection().getDouble("range", 5.0);
        this.explosionDamage = getSection().getDouble("damage", 15.0);
        this.chainReaction = getSection().getBoolean("chain-reaction", false);
        this.activateRadius = getSection().getDouble("activate-radius", 0.0);
        if (this.getSection().contains("effects"))
            this.effects = ChemistryManager.buildEffectParameterList(this.getSection().getConfigurationSection("effects"));
        else
            this.effects = new ArrayList<>();
    }


    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (activateRadius == 0.0)
            return;
        Entity entity = gameEntity.getEntity();
        if (entity.getTicksLived() % 20 != 0 || (!(gameEntity instanceof IGameLivingEntity gameLivingEntity)))
            return;

        IGameAlly ally = GameUtil.getNearestAttackableAlly(entity, explosionRange);
        if (ally == null)
            return;

        gameLivingEntity.kill(null, DamageReason.EXPLOSION);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        IDataContainer data = event.getGameEntity().getDataContainer();
        data.setBoolean("has-exploded", false);
    }

    @Override
    public void onDeath(GameLivingEntityDeathEvent event) {
        IDataContainer container = event.getGameEntity().getDataContainer();
        if (container.getBoolean("has-exploded"))
            return;

        Explosion explosion = new Explosion(event.getGameEntity().getEntity(), explosionRange, explosionDamage, false, this.effects);
        explosion.spawn();
        container.setBoolean("has-exploded", true);
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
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
