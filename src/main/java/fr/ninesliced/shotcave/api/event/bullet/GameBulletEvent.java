package fr.ninesliced.shotcave.api.event.bullet;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;

public class GameBulletEvent extends GameEvent {
    private final IBullet bullet;

    public GameBulletEvent(IBullet bullet) {
        super(bullet.getGame());

        this.bullet = bullet;
    }

    public IBullet getBullet() {
        return bullet;
    }
}
