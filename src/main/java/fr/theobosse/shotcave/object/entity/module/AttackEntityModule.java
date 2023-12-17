package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import org.bukkit.configuration.ConfigurationSection;

public class AttackEntityModule extends GameEntityModule {

    private double damage;

    public AttackEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        this.damage = section.getDouble("damage", 1);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;

        livingEntity.damage(null, damage, DamageReason.UNKNOWN);
    }
}
