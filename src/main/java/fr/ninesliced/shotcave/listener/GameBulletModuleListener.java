package fr.ninesliced.shotcave.listener;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletExpireEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameBulletModuleListener implements Listener {
    @EventHandler
    public void onShoot(GameBulletShootEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
    }

    @EventHandler
    public void onTravel(GameBulletTravelEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
    }

    @EventHandler
    public void onHit(GameBulletHitEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
    }

    @EventHandler
    public void onExpire(GameBulletExpireEvent event) {
        IBullet bullet = event.getBullet();
        if (bullet.getBulletConfig() == null)
            return;

        VariablesPackage variablesPackage = new VariablesPackage(bullet);
        bullet.getBulletConfig().actions(event, variablesPackage, bullet);
    }
}
