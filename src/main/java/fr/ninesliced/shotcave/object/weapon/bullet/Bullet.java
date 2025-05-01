package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

public abstract class Bullet extends GameObject implements IBullet {
    protected final World world;
    protected final Location bulletLoc;
    protected final Vector bulletDir;
    protected final IGunObject weapon;
    protected final BulletConfig bulletConfig;
    protected final IGameEntity shooter;
    private final ContextVariables context;
    private final DecoratorParticle decorator;

    protected double distanceTravelled = 0.0;
    protected double particleProgress = 0.25; // minium distance for particle to spawn

    public Bullet(IGame game, Location bulletLoc, Vector bulletDir, IGunObject weapon, IGameEntity shooter) {
        super(game);

        this.world = bulletLoc.getWorld();
        this.bulletLoc = bulletLoc.clone();
        this.bulletDir = bulletDir.clone();
        this.bulletConfig = weapon.getGun().getBulletConfig();
        this.weapon = weapon;
        this.shooter = shooter;

        DecoratorParticle decorator = weapon.getGun().getDecorator();
        this.decorator = decorator != null ? decorator.clone() : null;

        this.context = new ContextVariables();
        setVariables(this.context, "bullet");
    }

    public ContextVariables getContextVariables() {
        return this.context;
    }

    public void setVariables(ContextVariables contextVariables, String id) {
        contextVariables.setString(id + "_type", weapon.getGun().getCategory());
        if (bulletConfig != null) {
            contextVariables.setString(id + "_id", bulletConfig.getId());

            PropertyWrapper wrapper = bulletConfig.getProperties().clone();
            wrapper.merge(weapon.getWeapon().getProperties(), true);

            wrapper.getProperties().forEach((key, value) -> {
                contextVariables.setString(key, () -> String.valueOf(value));
            });
        }

        contextVariables.setString(id + "_loc_x", () -> String.valueOf(bulletLoc.getX()));
        contextVariables.setString(id + "_loc_y", () -> String.valueOf(bulletLoc.getY()));
        contextVariables.setString(id + "_loc_z", () -> String.valueOf(bulletLoc.getZ()));

        contextVariables.setString(id + "_dir_x", () -> String.valueOf(bulletDir.getX()));
        contextVariables.setString(id + "_dir_y", () -> String.valueOf(bulletDir.getY()));
        contextVariables.setString(id + "_dir_z", () -> String.valueOf(bulletDir.getZ()));

        contextVariables.setString(id + "_distance", () -> String.valueOf(distanceTravelled));
    }

    public abstract boolean move();

    public World getWorld() {
        return world;
    }

    public Location getLocation() {
        return bulletLoc;
    }

    public Vector getBulletDir() {
        return bulletDir;
    }

    public IGunObject getWeapon() {
        return weapon;
    }

    public IGameEntity getShooter() {
        return shooter;
    }

    public double getDistanceTravelled() {
        return distanceTravelled;
    }

    public double getParticleProgress() {
        return particleProgress;
    }

    public BulletConfig getBulletConfig() {
        return bulletConfig;
    }

    public DecoratorParticle getDecorator() {
        return decorator;
    }
}
