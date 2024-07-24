package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.object.entity.GameLivingEntity;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.DoubleResult;
import org.bukkit.entity.LivingEntity;

public class ScaleEntityModule extends GameEntityModule {

    private DoubleResult scale;

    public ScaleEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext context = getSection();

        scale = context.getDouble("scale", 1.0);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof GameLivingEntity livingEntity))
            return;

        livingEntity.setScale(scale.get(variablesPackage));
    }
}
