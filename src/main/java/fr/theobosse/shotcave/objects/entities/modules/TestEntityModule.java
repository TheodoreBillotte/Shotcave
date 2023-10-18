package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGamePlayer;
import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import org.bukkit.configuration.ConfigurationSection;

public class TestEntityModule extends GameEntityModule {
    private final String message;

    public TestEntityModule(ConfigurationSection section) {
        super(section);

        this.message = section.getString("message");
    }

    @Override
    public void onDamaged(GameLivingEntityDamagedEvent event) {
        IGamePlayer damager = event.getGamePlayerDamager();
        if (damager != null && damager.getPlayer().getPlayer() != null) {
            damager.getPlayer().getPlayer().sendMessage(message);
        }
    }
}
