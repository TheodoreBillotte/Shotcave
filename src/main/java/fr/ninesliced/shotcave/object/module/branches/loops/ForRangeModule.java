package fr.ninesliced.shotcave.object.module.branches.loops;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.StringResult;

import java.util.List;

public class ForRangeModule extends GameAction {
    private ConfigModuleContainer container;
    private IntResult start;
    private IntResult end;
    private IntResult step;
    private StringResult varname;

    public ForRangeModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        ConfigurationContext rangeSection = section.getConfigurationSection("range");
        this.container = new ConfigModuleContainer(section.getConfigurationSection(), List.of("range"));

        if (rangeSection == null) {
            this.varname = section.getString("varname", "index");
            this.end = section.getInt("range", 0);
            return;
        }

        this.start = rangeSection.getInt("start", 0);
        this.end = rangeSection.getInt("end", 0);
        this.step = rangeSection.getInt("step", 1);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        String varname = this.varname.get(variablesPackage);
        int start = 0;
        int step = 1;
        if (this.start != null)
            start = this.start.get(variablesPackage);
        int end = this.end.get(variablesPackage);
        if (this.step != null)
            step = this.step.get(variablesPackage);

        ContextVariables indexContext = new ContextVariables();
        variablesPackage.pushLocalVariable(indexContext);

        if (step > 0) {
            for (int i = start; i < end; i += step) {
                indexContext.setString(varname, String.valueOf(i));
                container.action(event, variablesPackage, object);
            }
        } else {
            for (int i = start; i > end; i += step) {
                indexContext.setString("index", String.valueOf(i));
                container.action(event, variablesPackage, object);
            }
        }

        variablesPackage.popLocalVariable();
    }
}
