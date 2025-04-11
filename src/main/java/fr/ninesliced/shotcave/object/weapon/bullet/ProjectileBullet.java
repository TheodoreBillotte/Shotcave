package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletTravelEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.bullet.GameBulletModule;
import fr.ninesliced.shotcave.api.object.weapons.IGun;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.object.weapon.projectile_gun.ProjectileGun;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;

public class ProjectileBullet extends Bullet {
    private final Projectile projectile;
    private Location previousLocation;

    public ProjectileBullet(IGame game, Location bulletLoc, Vector bulletDir, IGun weapon, IGameEntity shooter, double bulletSpeed) {
        super(game, bulletLoc, bulletDir, weapon, shooter);
        this.bulletDir.multiply(bulletSpeed);

        ProjectileGun projGun = (ProjectileGun) weapon;
        this.projectile = projGun.shootProjectile(shooter, bulletLoc, bulletDir, projGun.getDamage());
        this.previousLocation = bulletLoc.clone();

        move();
        BulletManager.getInstance().registerBullet(this);
    }

    @Override
    public boolean move() {
        if (projectile.isDead())
            return false;

        this.distanceTravelled += projectile.getLocation().distance(previousLocation);
        this.previousLocation = projectile.getLocation();

        GameBulletTravelEvent event = new GameBulletTravelEvent(this);
        Bukkit.getPluginManager().callEvent(event);

        VariablesPackage variablesPackage = new VariablesPackage(this);
        this.getBulletConfig().getModules(GameBulletModule.class).forEach(m -> m.onTravel(event, variablesPackage));

        return true;
    }

    public Projectile getProjectile() {
        return projectile;
    }
}
