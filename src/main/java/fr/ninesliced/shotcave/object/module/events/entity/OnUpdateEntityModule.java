package fr.ninesliced.shotcave.object.module.events.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnUpdateEntityModule extends GameAction implements IUpdateModule {
    private ConfigModuleContainer moduleContainer;
    private int cooldown;

    public OnUpdateEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        List<String> blacklist = List.of("cooldown");

        this.cooldown = section.getInt("cooldown", 0);
        this.moduleContainer = new ConfigModuleContainer(section, "modules");
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        setLivingTime(object, getLivingTime(object) + 1);
        if (cooldown > 0 && getLivingTime(object) == cooldown)
            return;

        setLivingTime(object, 0);
        moduleContainer.action(event, variablesPackage, object);
    }

    private int getLivingTime(IModularObject object) {
        if (!object.getContextVariables().contains("on-update-living-time")) {
            object.getContextVariables().setInt("on-update-living-time", 0);
            return 0;
        }

        return object.getContextVariables().getValue("on-update-living-time").getInt();
    }

    private void setLivingTime(IModularObject object, int time) {
        object.getContextVariables().setInt("on-update-living-time", time);
    }
}
