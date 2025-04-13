package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IGameAction;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.apache.logging.log4j.util.TriConsumer;
import org.bukkit.block.Block;

public class ModuleUtil {
    public static <T extends GameEntityEvent, A extends IGameAction> void callModuleEvent(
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

    public static <T extends GameEntityEvent, A extends IUpdateModule> void callUpdateModuleEvent(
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

    public static ContextVariables getBlockVariables(Block hitBlock, String prefix) {
        ContextVariables variables = new ContextVariables();
        variables.setValue(prefix + "_x", String.valueOf(hitBlock.getX()));
        variables.setValue(prefix + "_y", String.valueOf(hitBlock.getY()));
        variables.setValue(prefix + "_z", String.valueOf(hitBlock.getZ()));
        variables.setValue(prefix + "_world", hitBlock.getWorld().getName());
        variables.setValue(prefix + "_type", hitBlock.getType().name());
        return variables;
    }

    public static ContextVariables getEntityVariables(IGameEntity hitEntity, String entity) {
        ContextVariables variables = new ContextVariables();
        hitEntity.setEntityVariables(variables, entity);
        return variables;
    }
}
