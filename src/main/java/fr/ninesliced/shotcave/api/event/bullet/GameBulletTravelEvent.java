package fr.ninesliced.shotcave.api.event.bullet;

import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;

public class GameBulletTravelEvent extends GameBulletEvent {
    public GameBulletTravelEvent(Bullet bullet) {
        super(bullet);
    }

    public double getDistance() {
        return getBullet().getDistanceTravelled();
    }
}
