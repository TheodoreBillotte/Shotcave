package fr.ninesliced.shotcave.api.event.bullet;

import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;
import org.bukkit.block.Block;

public class GameBulletHitEvent extends GameBulletEvent {
    private final IGameEntity hitEntity;
    private final Block hitBlock;

    public GameBulletHitEvent(Bullet bullet, IGameEntity hitEntity, Block hitBlock) {
        super(bullet);
        this.hitEntity = hitEntity;
        this.hitBlock = hitBlock;
    }

    public IGameEntity getHitEntity() {
        return hitEntity;
    }

    public Block getHitBlock() {
        return hitBlock;
    }

    public double getDistance() {
        return getBullet().getDistanceTravelled();
    }
}
