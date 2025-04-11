package fr.ninesliced.shotcave.api.object.module.bullet;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletExpireEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletShootEvent;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GameBulletModule extends GameBulletAction {
    public GameBulletModule(ConfigurationContext section) {
        super(section);
    }

    public void onShoot(GameBulletShootEvent event, VariablesPackage variablesPackage) {}
    public void onHit(GameBulletHitEvent event, VariablesPackage variablesPackage) {}
    public void onHitBlock(GameBulletHitEvent event, VariablesPackage variablesPackage) {}
    public void onHitEntity(GameBulletHitEvent event, VariablesPackage variablesPackage) {}
    public void onExpire(GameBulletExpireEvent event, VariablesPackage variablesPackage) {}
    public void onTravel(GameBulletTravelEvent event, VariablesPackage variablesPackage) {}
}
