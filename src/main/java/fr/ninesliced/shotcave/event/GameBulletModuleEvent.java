package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletExpireEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.object.module.bullet.GameBulletModule;
import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameBulletModuleEvent implements Listener {
    @EventHandler
    public void onShoot(GameBulletShootEvent event) {
        Bullet bullet = event.getBullet();

        VariablesPackage variablesPackage = new VariablesPackage(bullet);
        bullet.getBulletConfig().getModules(GameBulletModule.class)
                .forEach(module -> module.onShoot(event, variablesPackage));
    }

    @EventHandler
    public void onHit(GameBulletHitEvent event) {
        Bullet bullet = event.getBullet();

        VariablesPackage variablesPackage = new VariablesPackage(bullet);
        bullet.getBulletConfig().getModules(GameBulletModule.class)
                .forEach(module -> module.onHit(event, variablesPackage));

        if (event.getHitBlock() != null) {
            variablesPackage.pushLocalVariable(ModuleUtil.getBlockVariables(event.getHitBlock(), "block"));
            bullet.getBulletConfig().getModules(GameBulletModule.class)
                    .forEach(module -> module.onHitBlock(event, variablesPackage));
            variablesPackage.popLocalVariable();
        } else if (event.getHitEntity() != null) {
            variablesPackage.pushLocalVariable(ModuleUtil.getEntityVariables(event.getHitEntity(), "entity"));
            bullet.getBulletConfig().getModules(GameBulletModule.class)
                    .forEach(module -> module.onHitEntity(event, variablesPackage));
        }
    }

    @EventHandler
    public void onExpire(GameBulletExpireEvent event) {
        Bullet bullet = event.getBullet();

        VariablesPackage variablesPackage = new VariablesPackage(bullet);
        bullet.getBulletConfig().getModules(GameBulletModule.class)
                .forEach(module -> module.onExpire(event, variablesPackage));
    }
}
