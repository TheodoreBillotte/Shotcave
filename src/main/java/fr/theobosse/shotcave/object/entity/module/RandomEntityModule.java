package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.object.entity.module.custom.ModuleContainer;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class RandomEntityModule extends GameEntityModule {
    private ModuleContainer moduleContainer;
    private int probability;

    public RandomEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        List<String> blacklist = section.getStringList("probability");

        this.probability = section.getInt("probability", 0);
        this.moduleContainer = new ModuleContainer(section, blacklist);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        GameMath gameMath = new GameMath(event.getGame());
        if (gameMath.randInt(0, 100) > probability)
            return;

        moduleContainer.getModules().forEach(module -> module.onSpawn(event, variablesPackage));
    }
}
