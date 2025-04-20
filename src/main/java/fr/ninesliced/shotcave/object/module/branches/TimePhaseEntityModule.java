package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.tool.Tuple;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class TimePhaseEntityModule extends GameAction implements IUpdateModule {

    private final String PHASE_PROPERTY = "time-phase";
    private final String TIME_PROPERTY = "living-time-phase";

    private final List<Tuple<ConfigModuleContainer, Integer>> moduleContainers = new ArrayList<>();

    public TimePhaseEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        int defaultDelay = section.getInt("phase-delay", 20);

        moduleContainers.clear();
        for (String key : section.getKeys(false)) {
            if (key.equals("phase-delay")) continue;

            ConfigurationSection phaseSection = section.getConfigurationSection(key);
            if (phaseSection == null)
                continue;

            int delay;
            if (phaseSection.contains("cooldown") && phaseSection.isInt("cooldown"))
                delay = phaseSection.getInt("cooldown");
            else
                delay = defaultDelay;

            moduleContainers.add(new Tuple<>(new ConfigModuleContainer(phaseSection, "modules"), delay));
        }
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameEntitySpawnEvent))
            return;

        setPhase(object, 0);
        setLivingTime(object, 0);
        moduleContainers.getFirst().getA().action(event, variablesPackage, object);
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        int currentPhase = getPhase(object);
        Tuple<ConfigModuleContainer, Integer> phase = this.moduleContainers.get(currentPhase);

        setLivingTime(object, getLivingTime(object) + 1);
        if (getLivingTime(object) == phase.getB()) {
            currentPhase = (currentPhase + 1) % moduleContainers.size();
            setPhase(object, currentPhase);
            setLivingTime(object, 0);
            moduleContainers.get(currentPhase).getA().action(event, variablesPackage, object);
        }

        moduleContainers.get(currentPhase).getA().getUpdateModules().forEach(m -> m.onUpdate(event, variablesPackage, object));
    }

    public int getPhase(IModularObject object) {
        if (!object.getContextVariables().contains(PHASE_PROPERTY)) {
            setPhase(object, 0);
            return 0;
        }

        return object.getContextVariables().getValue(PHASE_PROPERTY).getInt();
    }

    public void setPhase(IModularObject object, int phase) {
        object.getContextVariables().setInt(PHASE_PROPERTY, phase);
    }

    public int getLivingTime(IModularObject object) {
        if (!object.getContextVariables().contains(TIME_PROPERTY)) {
            object.getContextVariables().setInt(TIME_PROPERTY, 0);
            return 0;
        }

        return object.getContextVariables().getValue(TIME_PROPERTY).getInt();
    }

    public void setLivingTime(IModularObject object, int time) {
        object.getContextVariables().setInt(TIME_PROPERTY, time);
    }
}
