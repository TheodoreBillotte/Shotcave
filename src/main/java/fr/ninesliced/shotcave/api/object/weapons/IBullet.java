package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import fr.ninesliced.shotcave.object.weapon.bullet.DecoratorParticle;
import org.bukkit.Location;
import org.bukkit.util.Vector;

public interface IBullet extends IModularObject {
    double getDistanceTravelled();
    Location getLocation();
    Vector getDirection();
    double getDamage();

    BulletConfig getBulletConfig();
    IGameEntity getShooter();
    IGunObject getWeapon();

    void hit(IGameEntity victim, Location hitLocation);
    boolean move();

}
