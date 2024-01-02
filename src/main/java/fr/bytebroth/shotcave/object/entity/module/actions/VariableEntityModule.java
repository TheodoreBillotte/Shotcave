package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.StringResult;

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
