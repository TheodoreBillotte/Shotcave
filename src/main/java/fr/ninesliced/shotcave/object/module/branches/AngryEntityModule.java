package fr.ninesliced.shotcave.object.module.branches;

import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.event.entities.living_entity.GameLivingEntityDamagedEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.object.module.tools.ConfigModuleContainer;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariableValue;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.Cancellable;

public class AngryEntityModule extends GameAction implements IUpdateModule {

    public static final String ANGRY_PROPERTY = "angry";
    public ConfigModuleContainer moduleContainer = new ConfigModuleContainer();

    public AngryEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        String path = section.getName().equals("angry") ? "" : "angry";
        moduleContainer = new ConfigModuleContainer(section, path);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (isAngry(object)) {
            moduleContainer.action(event, variablesPackage, object);
            return;
        }

        if (event instanceof GameEntitySpawnEvent) {
            setAngry(object, false);
        } else if (event instanceof GameLivingEntityDamagedEvent damagedEvent) {
            onDamaged(damagedEvent, variablesPackage, object);
        }

        if (event instanceof Cancellable cancellable)
            cancellable.setCancelled(true);
    }

    public void onDamaged(GameLivingEntityDamagedEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (event.getDamage() <= 0)
            return;

        setAngry(object, true);
        event.getGameLivingEntity().setShowHealth(true);
        moduleContainer.action(event, variablesPackage, object);
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variables, IModularObject object) {
        if (isAngry(object))
            moduleContainer.getUpdateModules().forEach(m -> m.onUpdate(event, variables, object));
    }

    private void setAngry(IModularObject object, boolean isAngry) {
        object.getContextVariables().setString("angry", isAngry ? "true" : "false");
    }

    public boolean isAngry(IModularObject object) {
        VariableValue value = object.getContextVariables().getValue(ANGRY_PROPERTY);
        if (value == null)
            return false;
        return value.getString().equalsIgnoreCase("true");
    }
}
