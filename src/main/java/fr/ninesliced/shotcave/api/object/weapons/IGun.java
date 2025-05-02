package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import fr.ninesliced.shotcave.object.weapon.bullet.DecoratorParticle;

import java.util.List;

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
    List<DecoratorParticle> getDecorators();
}
