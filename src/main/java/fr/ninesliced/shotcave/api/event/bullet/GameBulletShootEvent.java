package fr.ninesliced.shotcave.api.event.bullet;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;

public class GameBulletShootEvent extends GameBulletEvent {
    public GameBulletShootEvent(Bullet bullet) {
        super(bullet);
    }

    public IGameEntity getShooter() {
        return this.getBullet().getShooter();
    }
}
