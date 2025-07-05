package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateDamagedEvent;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.WeaponManager;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.block.Block;

public class ModuleUtil {
    public static <T extends GameEntityEvent> void callEntityModuleEvent(T event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        callEntityModuleEvent(event, gameEntity);
    }

    public static <T extends GameEvent> void callEntityModuleEvent(T event, IGameConfigurableEntity gameEntity) {
        VariablesPackage variables = new VariablesPackage(gameEntity);

        gameEntity.getMobConfig().getModules().forEach(
                module -> module.action(event, variables, gameEntity)
        );

        ArmorManager.getInstance().getFullArmor(gameEntity).forEach(
                armor -> {
                    variables.pushLocalVariable(armor.getContextVariables());
                    armor.getArmor().getModules().forEach(
                            module -> module.action(event, variables, armor)
                    );
                    variables.popLocalVariable();
                }
        );

        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        ArmorManager.getInstance().getArmorSetStep(livingEntity).forEach(
                armorSetStep -> {
                    variables.pushLocalVariable(armorSetStep.getContextVariables());
                    armorSetStep.getArmorSetStep().getArmorSet().getModules().forEach(
                            module -> module.action(event, variables, armorSetStep)
                    );
                    armorSetStep.getArmorSetStep().getModules().forEach(
                            module -> module.action(event, variables, armorSetStep)
                    );
                    variables.popLocalVariable();
                }
        );

        livingEntity.getEffects().forEach(effect -> {
            variables.pushLocalVariable(effect.getContextVariables());
            effect.getEffect().getModules().forEach(
                    module -> module.action(event, variables, livingEntity)
            );
            variables.popLocalVariable();
        });
    }

    public static <T extends GameEntityEvent> void callUpdateEntityModuleEvent(T event) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        callUpdateEntityModuleEvent(event, gameEntity);
    }

    public static <T extends GameEvent> void callUpdateEntityModuleEvent(T event, IGameConfigurableEntity gameEntity) {
        VariablesPackage variables = new VariablesPackage(gameEntity);

        variables.pushLocalVariable(gameEntity.getContextVariables());
        gameEntity.getMobConfig().getUpdateModules().forEach(
                module -> module.onUpdate(event, variables, gameEntity)
        );
        variables.popLocalVariable();

        ArmorManager.getInstance().getFullArmor(gameEntity).forEach(
                armor -> {
                    variables.pushLocalVariable(armor.getContextVariables());
                    armor.getArmor().getUpdateModules().forEach(
                            module -> module.onUpdate(event, variables, armor)
                    );
                    variables.popLocalVariable();
                }
        );

        if (!(gameEntity instanceof IGameLivingEntity livingEntity))
            return;

        ArmorManager.getInstance().getArmorSetStep(livingEntity).forEach(
                armorSetStep -> {
                    variables.pushLocalVariable(armorSetStep.getContextVariables());
                    armorSetStep.getArmorSetStep().getArmorSet().getUpdateModules().forEach(
                            module -> module.onUpdate(event, variables, armorSetStep)
                    );
                    armorSetStep.getArmorSetStep().getUpdateModules().forEach(
                            module -> module.onUpdate(event, variables, armorSetStep)
                    );
                    variables.popLocalVariable();
                }
        );

        livingEntity.getEffects().forEach(effect -> {
            variables.pushLocalVariable(effect.getContextVariables());
            effect.getEffect().getUpdateModules().forEach(
                    module -> module.onUpdate(event, variables, livingEntity)
            );
            variables.popLocalVariable();
        });
    }

    public static ContextVariables getBlockVariables(Block hitBlock, String prefix) {
        ContextVariables variables = new ContextVariables();
        variables.setString(prefix + "_x", String.valueOf(hitBlock.getX()));
        variables.setString(prefix + "_y", String.valueOf(hitBlock.getY()));
        variables.setString(prefix + "_z", String.valueOf(hitBlock.getZ()));
        variables.setString(prefix + "_world", hitBlock.getWorld().getName());
        variables.setString(prefix + "_type", hitBlock.getType().name());
        return variables;
    }

    public static ContextVariables getEntityVariables(IGameEntity hitEntity, String entity) {
        ContextVariables variables = new ContextVariables();
        hitEntity.setVariables(variables, entity);
        return variables;
    }

    public static Location getLocationFromEvent(GameEvent event) {
        return switch (event) {
            case GameEntityEvent entityEvent -> entityEvent.getGameEntity().getEntity().getLocation();
            case GameBulletEvent bulletEvent -> bulletEvent.getBullet().getLocation();
            case GameLootCrateEvent lootCrateEvent -> lootCrateEvent.getLootCrate().getBlock().getLocation();
            case null, default -> null;
        };
    }

    public static IGameEntity getEntityFromEvent(GameEvent event) {
        return switch (event) {
            case GameEntityEvent entityEvent -> entityEvent.getGameEntity();
            case GameBulletEvent bulletEvent -> bulletEvent.getBullet().getShooter();
            case GameLootCrateEvent lootCrateEvent -> lootCrateEvent.getOpener();
            case null, default -> null;
        };
    }

    public static IWeaponObject getWeaponFromEvent(GameEvent event) {
        return switch (event) {
            case GameBulletEvent bulletEvent -> bulletEvent.getBullet().getWeapon();
            case GameLootCrateDamagedEvent damageEvent -> damageEvent.getWeapon();
            case GameEntityEvent entityEvent -> {
                IGameEntity damager = entityEvent.getGameEntity();
                if (!(damager instanceof IGameLivingEntity damagerEntity)) {
                    yield null;
                }
                yield WeaponManager.getInstance().getWeapon(damagerEntity);
            }
            case null, default -> null;
        };
    }

    public static boolean getIsBossFromEvent(GameEvent event) {
        if (event instanceof GameEntityEvent entityEvent)
            return entityEvent.getGameEntity().isBoss();
        return false;
    }
}
