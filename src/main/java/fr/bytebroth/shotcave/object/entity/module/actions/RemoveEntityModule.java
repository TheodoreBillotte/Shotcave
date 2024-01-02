package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class RemoveEntityModule extends GameEntityModule {
    private boolean remove;

    public RemoveEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        this.remove = section.getBoolean("remove", true);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!remove)
            return;
        event.getGameEntity().remove();
    }
}
