package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.sound.SoundPlayer;
import org.bukkit.Location;
import org.bukkit.util.Vector;

public interface IGunObject extends IWeaponObject, IModularObject {
    IGun getGun();

    int getMaxAmmo();
    int getAmmo();
    int getAmmoPerShot();
    int getBurstCount();
    int getBurstDelay();
    double getSpread();
    int getNumberBullets();
    double getLastCollectedTime();
    int getLastCollectedAmount();

    ISoundPlayer getShootSound();
    ISoundPlayer getNoAmmoSound();

    void setMaxAmmo(int maxAmmo);
    void setAmmo(int ammo);
    void setAmmoPerShot(int ammoPerShot);
    void setBurstCount(int burstCount);
    void setBurstDelay(int burstDelay);
    void setSpread(double spread);
    void setNumberBullets(int numberBullets);
    void setLastCollectedTime(double lastCollectedTime);
    void setLastCollectedAmount(int lastCollectedAmmo);

    boolean shoot(IGameEntity shooter);
    boolean shoot(IGameEntity shooter, Vector direction);
    boolean shoot(IGameEntity shooter, Location location);
    boolean shoot(IGameEntity shooter, Location location, Vector direction);
    void shootBullet(IGameEntity shooter, Location location, Vector direction);
    void update();
}
