package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import fr.ninesliced.shotcave.object.weapon.bullet.DecoratorParticle;
import org.bukkit.Location;
import org.bukkit.util.Vector;

public interface IBullet extends IModularObject {
    double getDistanceTravelled();
    Location getLocation();
    Vector getDirection();

    DecoratorParticle getDecorator();
    BulletConfig getBulletConfig();
    IGameEntity getShooter();
    IGunObject getWeapon();

    boolean move();

}
