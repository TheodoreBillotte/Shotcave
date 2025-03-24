package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class SpeedEntityModule extends GameEntityModule {
    private DoubleResult speed;

    public SpeedEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.speed = section.getDouble("speed", 1);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity livingEntity))
            return;
        livingEntity.setSpeed(speed.get(variablesPackage));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}
