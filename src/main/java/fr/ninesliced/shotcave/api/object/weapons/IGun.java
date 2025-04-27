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
    int getNumberBullets();

    ISoundPlayer getShootSound();
    ISoundPlayer getNoAmmoSound();

    BulletConfig getBulletConfig();
}
