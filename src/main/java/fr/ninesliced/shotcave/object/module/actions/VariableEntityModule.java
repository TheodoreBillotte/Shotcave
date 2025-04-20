package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariableValue;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.StringResult;

public class VariableEntityModule extends GameAction {
    private StringResult name;
    private StringResult value;

    public VariableEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.name = section.getString("name", null);
        this.value = section.getString("value", null);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        String name = this.name.get(variablesPackage);
        String value = this.value.get(variablesPackage);

        if (name == null || value == null)
            return;

        VariableValue variableValue = variablesPackage.getValue(name);
        if (variableValue != null)
            variableValue.setValue(value);
        else
            object.getContextVariables().setString(name, value);
    }
}
