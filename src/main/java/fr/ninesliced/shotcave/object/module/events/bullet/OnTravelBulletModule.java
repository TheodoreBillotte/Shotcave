package fr.ninesliced.shotcave.object.module.events.bullet;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariableValue;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class OnTravelBulletModule extends GameAction {
    private ConfigModuleContainer moduleContainer;
    private double distance;

    public OnTravelBulletModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.distance = section.getDouble("distance", 0);
        this.moduleContainer = new ConfigModuleContainer(section, "modules");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(event instanceof GameBulletTravelEvent travelEvent))
            return;

        double travelledDistance = getTravelledDistance(object);
        double diff = travelEvent.getDistance() - travelledDistance;
        if (diff < 0)
            return;

        double remainingDistance = getRemainingDistance(object) + diff;
        setTravelledDistance(object, travelEvent.getDistance());
        if (travelledDistance > 0 && remainingDistance < distance) {
            setRemainingDistance(object, remainingDistance);
            return;
        }

        setRemainingDistance(object, remainingDistance % distance);
        moduleContainer.action(event, variablesPackage, object);
    }

    private double getTravelledDistance(IModularObject object) {
        ContextVariables variables = object.getContextVariables();
        VariableValue value = variables.getValue("travelled-distance");
        if (value == null) {
            variables.setDouble("travelled-distance", 0d);
            return 0d;
        }

        return value.getDouble();
    }

    private void setTravelledDistance(IModularObject object, double distance) {
        ContextVariables variables = object.getContextVariables();
        variables.setDouble("travelled-distance", distance);
    }

    private double getRemainingDistance(IModularObject object) {
        ContextVariables variables = object.getContextVariables();
        VariableValue value = variables.getValue("remaining-distance");
        if (value == null) {
            variables.setDouble("remaining-distance", this.distance);
            return this.distance;
        }

        return value.getDouble();
    }

    private void setRemainingDistance(IModularObject object, double distance) {
        ContextVariables variables = object.getContextVariables();
        variables.setDouble("remaining-distance", distance);
    }
}
