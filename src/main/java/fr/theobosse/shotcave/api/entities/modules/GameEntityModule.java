package fr.theobosse.shotcave.api.entities.modules;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.*;
import org.bukkit.configuration.ConfigurationSection;

public abstract class GameEntityModule {

    private final ConfigurationSection section;

    public GameEntityModule(ConfigurationSection section) {
        this.section = section;
    }

      ///////////////////////////
     //     ENTITY EVENTS     //
    ///////////////////////////
    public void onSpawn(GameEntitySpawnEvent event) {}
    public void onDeath(GameLivingEntityDeathEvent event) {}
    public void onDamaged(GameLivingEntityDamagedEvent event) {}
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {}
    public void onDamagingGamePlayer(GameLivingEntityDamageGamePlayerEvent event) {}
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {}

    public ConfigurationSection getSection() {
        return section;
    }
}
