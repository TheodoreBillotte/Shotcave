package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.object.entity.module.custom.Phase;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnUpdateEntityModule extends GameEntityUpdateModule {
    private Phase phase;
    private int delay;

    public OnUpdateEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        List<String> blacklist = List.of("delay");

        this.delay = section.getInt("delay", 0);
        this.phase = new Phase(section, blacklist);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        event.getGameEntity().getEntity().setTicksLived(1);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (delay > 0 && gameEntity.getEntity().getTicksLived() % delay != 0)
            return;

        phase.getModules().forEach(module -> module.onSpawn(new GameEntitySpawnEvent(gameEntity)));
    }
}
