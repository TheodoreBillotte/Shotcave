package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import org.bukkit.Location;

public interface IBullet extends IModularObject {
    double getDistanceTravelled();
    Location getLocation();

    BulletConfig getBulletConfig();
    IGameEntity getShooter();
    IGunObject getWeapon();

    boolean move();
}
