package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamageGameLivingEntityEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.Phase;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnDamageEntityModule extends GameEntityModule {
    private Phase phase;
    private boolean cancel;
    private int damage;

    public OnDamageEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        List<String> blacklist = List.of("cancel", "damage");

        this.cancel = section.getBoolean("cancel", false);
        this.damage = section.getInt("damage", -1);
        phase = new Phase(section, blacklist);
    }

    @Override
    public void onDamagingGameLivingEntity(GameLivingEntityDamageGameLivingEntityEvent event) {
        event.setCancelled(cancel);
        if (damage > 0)
            event.setDamage(damage);

        phase.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameLivingEntity())));
    }
}
