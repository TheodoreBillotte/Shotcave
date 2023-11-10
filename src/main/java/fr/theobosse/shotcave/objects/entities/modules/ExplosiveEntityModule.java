package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.manager.ChemManager;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.objects.Explosion;
import org.bukkit.configuration.ConfigurationSection;
import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;

public class ExplosiveEntityModule extends GameEntityModule {
    private double explosionRange;
    private double explosionDamage;
    private boolean chainReaction;
    private ArrayList<GameEffectParameters> effects;

    public ExplosiveEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.explosionRange = getSection().getDouble("range", 5.0);
        this.explosionDamage = getSection().getDouble("damage", 15.0);
        this.chainReaction = getSection().getBoolean("chain-reaction", false);
        if (this.getSection().contains("effects"))
            this.effects = ChemManager.buildEffectParameterList(this.getSection().getConfigurationSection("effects"));
        else
            this.effects = new ArrayList<>();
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
        if (!chainReaction || !event.getReason().equals(DamageReason.EXPLOSION) || event.getGameEntity().getEntity().isDead()
            || event.getGameLivingEntity().getHealth() <= 0 || !event.getGameLivingEntity().isAlive() || container.getBoolean("has-exploded"))
            return;

        event.getGameLivingEntity().kill(event.getGamePlayerDamager(), event.getReason());
    }
}
