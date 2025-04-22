package fr.ninesliced.shotcave.event;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletExpireEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.tool.ModuleUtil;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameBulletModuleEvent implements Listener {
    @EventHandler
    public void onShoot(GameBulletShootEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);

        variablesPackage.pushLocalVariable(bullet.getContextVariables());
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
        variablesPackage.popLocalVariable();
    }

    @EventHandler
    public void onTravel(GameBulletTravelEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);

        variablesPackage.pushLocalVariable(bullet.getContextVariables());
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
        variablesPackage.popLocalVariable();
    }

    @EventHandler
    public void onHit(GameBulletHitEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);

        variablesPackage.pushLocalVariable(bullet.getContextVariables());
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
        variablesPackage.popLocalVariable();
    }

    @EventHandler
    public void onExpire(GameBulletExpireEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);

        variablesPackage.pushLocalVariable(bullet.getContextVariables());
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
        variablesPackage.popLocalVariable();
    }
}
