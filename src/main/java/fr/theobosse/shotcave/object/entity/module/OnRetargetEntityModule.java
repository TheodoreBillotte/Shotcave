package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.event.entities.living_entity.GameLivingEntityChangeTargetEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnRetargetEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
    private boolean cancel;

    public OnRetargetEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        List<String> blacklist = List.of("cancel");

        this.cancel = section.getBoolean("cancel", false);
        this.moduleContainer = new ModuleContainer(section, blacklist);
    }

    @Override
    public void onTargetChanged(GameLivingEntityChangeTargetEvent event) {
        event.setCancelled(cancel);

        moduleContainer.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(event.getGameLivingEntity())));
    }
}
