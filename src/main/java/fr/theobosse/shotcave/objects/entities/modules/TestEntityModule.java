package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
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
    public void onUpdate(IGameEntity gameEntity) {
        gameEntity.getGame().broadcast(message);
    }
}
