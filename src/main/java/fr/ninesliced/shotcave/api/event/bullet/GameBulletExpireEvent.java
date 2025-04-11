package fr.ninesliced.shotcave.api.event.bullet;

import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;

public class GameBulletExpireEvent extends GameBulletEvent {
    public GameBulletExpireEvent(Bullet bullet) {
        super(bullet);
    }
}
