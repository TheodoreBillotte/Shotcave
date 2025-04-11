package fr.ninesliced.shotcave.api.event.bullet;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;

public class GameBulletEvent extends GameEvent {
    private final Bullet bullet;

    public GameBulletEvent(Bullet bullet) {
        super(bullet.getGame());

        this.bullet = bullet;
    }

    public Bullet getBullet() {
        return bullet;
    }
}
