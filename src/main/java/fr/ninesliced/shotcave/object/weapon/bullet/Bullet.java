package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

public abstract class Bullet extends GameObject {
    protected final World world;
    protected final Location bulletLoc;
    protected final Vector bulletDir;
    protected final IGun weapon;
    protected final BulletConfig bulletConfig;
    protected final IGameEntity shooter;
    private final ContextVariables context;

    protected double distanceTravelled = 0.0;
    protected double particleProgress = 0.25; // minium distance for particle to spawn

    public Bullet(IGame game, Location bulletLoc, Vector bulletDir, IGun weapon, IGameEntity shooter) {
        super(game);

        this.world = bulletLoc.getWorld();
        this.bulletLoc = bulletLoc.clone();
        this.bulletDir = bulletDir.clone();
        this.bulletConfig = weapon.getBulletConfig();
        this.weapon = weapon;
        this.shooter = shooter;

        this.context = new ContextVariables();
        setBulletVariables(this.context, "bullet");
    }

    public ContextVariables getContextVariables() {
        return this.context;
    }

    public void setBulletVariables(ContextVariables contextVariables, String id) {
        contextVariables.setValue(id + "_type", weapon.getCategory());
        contextVariables.setValue(id + "_id", bulletConfig.getId());

        contextVariables.setValue(id + "_loc_x", () -> String.valueOf(bulletLoc.getX()));
        contextVariables.setValue(id + "_loc_y", () -> String.valueOf(bulletLoc.getY()));
        contextVariables.setValue(id + "_loc_z", () -> String.valueOf(bulletLoc.getZ()));

        contextVariables.setValue(id + "_dir_x", () -> String.valueOf(bulletDir.getX()));
        contextVariables.setValue(id + "_dir_y", () -> String.valueOf(bulletDir.getY()));
        contextVariables.setValue(id + "_dir_z", () -> String.valueOf(bulletDir.getZ()));

        contextVariables.setValue(id + "_distance", () -> String.valueOf(distanceTravelled));
    }

    public abstract boolean move();

    public World getWorld() {
        return world;
    }

    public Location getBulletLoc() {
        return bulletLoc;
    }

    public Vector getBulletDir() {
        return bulletDir;
    }

    public IGun getWeapon() {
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
}
