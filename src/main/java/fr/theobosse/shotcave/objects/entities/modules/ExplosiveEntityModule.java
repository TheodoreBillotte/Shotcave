package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDeathEvent;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.objects.IDataContainer;
import fr.theobosse.shotcave.objects.Explosion;
import org.bukkit.configuration.ConfigurationSection;

public class ExplosiveEntityModule extends GameEntityModule {
    private final double explosionRange;
    private final double explosionDamage;
    private final boolean chainReaction;

    public ExplosiveEntityModule(ConfigurationSection section) {
        super(section);

        this.explosionRange = section.getDouble("range", 5.0);
        this.explosionDamage = section.getDouble("damage", 15.0);
        this.chainReaction = section.getBoolean("chain-reaction", false);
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

        Explosion.spawnFromEntity(event.getGameEntity().getEntity(), explosionRange, explosionDamage, false);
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
