package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.StringResult;

public class VariableEntityModule extends GameEntityModule {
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
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        String name = this.name.get(variablesPackage);
        String value = this.value.get(variablesPackage);
        if (name == null || value == null) return;

        event.getGameEntity().getContextVariables().setValue(name, value);
    }
}
