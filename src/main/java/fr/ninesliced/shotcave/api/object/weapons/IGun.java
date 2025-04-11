package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public interface IGun extends IWeapon {

    /////////////////////
    //     GETTERS     //
    /////////////////////

    int getMaxAmmo();
    int getAmmoPerShot();
    int getBurstCount();
    int getBurstDelay();

    double getSpread();

    ISoundPlayer getShootSound();
    ISoundPlayer getNoAmmoSound();

    BulletConfig getBulletConfig();


    /////////////////////////////
    //     IMPLEMENTATIONS     //
    /////////////////////////////

    boolean shoot(IGameEntity shooter);
    boolean shoot(IGameEntity shooter, Vector direction);
    boolean shoot(IGameEntity shooter, Location location);
    boolean shoot(IGameEntity shooter, Location location, Vector direction);
    void shootBullet(IGameEntity shooter, Location location, Vector direction);
    void playShootSound(Location location, ItemStack itemStack);
    void update(ItemStack itemStack);

}
