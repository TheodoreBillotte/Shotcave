package fr.theobosse.shotcave.object.entity.module.branches;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;

public class IfEntityModule extends GameEntityModule {

    public IfEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
    }
}
