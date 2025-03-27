package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.UpdateModule;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.apache.logging.log4j.util.TriConsumer;

public class ModuleUtil {
    public static <T extends GameEntityEvent, A extends GameAction> void callModuleEvent(
            T event,
            Class<A> moduleClass,
            TriConsumer<A, T, VariablesPackage> moduleMethod
    ) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        VariablesPackage variables = new VariablesPackage(gameEntity);

        gameEntity.getMobConfig().getModules(moduleClass).forEach(
                module -> moduleMethod.accept(module, event, variables)
        );

        ArmorManager.getInstance().getFullArmor(gameEntity).forEach(
                m -> m.getModules(moduleClass).forEach(
                        module -> moduleMethod.accept(module, event, variables)
                )
        );
    }

    public static <T extends GameEntityEvent, A extends UpdateModule> void callUpdateModuleEvent(
            T event,
            Class<A> moduleClass,
            TriConsumer<A, T, VariablesPackage> moduleMethod
    ) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        VariablesPackage variables = new VariablesPackage(gameEntity);

        gameEntity.getMobConfig().getUpdateModules(moduleClass).forEach(
                module -> moduleMethod.accept(module, event, variables)
        );

        ArmorManager.getInstance().getFullArmor(gameEntity).forEach(
                m -> m.getUpdateModules(moduleClass).forEach(
                        module -> moduleMethod.accept(module, event, variables)
                )
        );
    }
}
