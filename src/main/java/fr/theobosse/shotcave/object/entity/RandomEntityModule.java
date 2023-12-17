package fr.theobosse.shotcave.object.entity;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.Phase;
import fr.theobosse.shotcave.tool.GameMath;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class RandomEntityModule extends GameEntityModule {
    private Phase phase;
    private int probability;

    public RandomEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        List<String> blacklist = section.getStringList("probability");

        this.probability = section.getInt("probability", 0);
        this.phase = new Phase(section, blacklist);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        GameMath gameMath = new GameMath(event.getGame());
        if (gameMath.randInt(0, 100) > probability)
            return;

        phase.getModules().forEach(module -> module.onSpawn(event));
    }
}
