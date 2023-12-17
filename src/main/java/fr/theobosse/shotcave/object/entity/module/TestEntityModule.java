package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import org.bukkit.configuration.ConfigurationSection;

public class TestEntityModule extends GameEntityUpdateModule {
    private String message;

    public TestEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.message = getSection().getString("test", "Hello world!");
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        message = message.replace("{LOCATION}", event.getGameEntity().getEntity().getLocation().toString());
        event.getGameEntity().getGame().broadcast(message);
    }
}
