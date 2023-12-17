package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.Phase;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class DelayEntityModule extends GameEntityModule {
    private int duration;
    private Phase phase;

    public DelayEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        List<String> blacklist = List.of("duration");

        this.duration = section.getInt("duration", 0);
        this.phase = new Phase(section, blacklist);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> phase.getModules().forEach(module -> module.onSpawn(event)), duration);
    }
}
