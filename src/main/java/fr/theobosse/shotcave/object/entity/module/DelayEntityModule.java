package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector2i;

import java.util.List;

public class DelayEntityModule extends GameEntityModule {
    private Vector2i duration;
    private ModuleContainer moduleContainer;

    public DelayEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        List<String> blacklist = List.of("duration");

        this.duration = ConfigUtils.getRangeInt(section, "duration");
        this.moduleContainer = new ModuleContainer(section, blacklist);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        Bukkit.getScheduler().runTaskLater(Shotcave.instance, () -> moduleContainer.getModules().forEach(module -> module.onSpawn(event)), new GameMath(event.getGame()).randInt(duration));
    }
}
