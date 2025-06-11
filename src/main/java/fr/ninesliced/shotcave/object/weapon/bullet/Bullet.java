package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.bullet.GameBulletHitEvent;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Bukkit;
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
    protected double damage;

    protected double distanceTravelled = 0.0;
    protected double particleProgress = 0.25; // minium distance for particle to spawn

    public Bullet(IGame game, Location bulletLoc, Vector bulletDir, IGunObject weapon, IGameEntity shooter) {
        super(game);

        this.world = bulletLoc.getWorld();
        this.bulletLoc = bulletLoc.clone();
        this.bulletDir = bulletDir.clone();
        this.bulletConfig = weapon.getGun().getBulletConfig();
        this.damage = weapon.computeExtraDamage(shooter);
        this.weapon = weapon;
        this.shooter = shooter;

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

            wrapper.getProperties().forEach((key, value) ->
                    contextVariables.setString(key, () -> value, (v) -> bulletConfig.getProperties().getProperties().put(key, v)));
        }

        contextVariables.setDouble(id + "_loc_x", bulletLoc::getX, bulletLoc::setX);
        contextVariables.setDouble(id + "_loc_y", bulletLoc::getY, bulletLoc::setY);
        contextVariables.setDouble(id + "_loc_z", bulletLoc::getZ, bulletLoc::setZ);

        contextVariables.setDouble(id + "_dir_x", bulletDir::getX, bulletDir::setX);
        contextVariables.setDouble(id + "_dir_y", bulletDir::getY, bulletDir::setY);
        contextVariables.setDouble(id + "_dir_z", bulletDir::getZ, bulletDir::setZ);

        contextVariables.setDouble(id + "_distance", () -> distanceTravelled, (v) -> distanceTravelled = v);
        contextVariables.setDouble(id + "_damage", () -> damage, (v) -> damage = v);
    }

    public void hit(IGameEntity victim, Location hitLocation) {
        DamageReason reason = this instanceof LaserBullet ? DamageReason.RAYCAST : DamageReason.PROJECTILE;

        GameBulletHitEvent hitEvent = new GameBulletHitEvent(this, victim, null);
        Bukkit.getPluginManager().callEvent(hitEvent);

        if (!(victim instanceof IGameLivingEntity livingVictim))
            return;

        livingVictim.damage(shooter, damage, DamageReason.RAYCAST, hitLocation, this.weapon);

        this.applyEffectsToVictim(livingVictim);
        this.applyElementInteractions(livingVictim);
    }

    protected void applyEffectsToVictim(IGameLivingEntity victim) {
        if (victim == null)
            return;

        double durationBonus = shooter instanceof IGameLivingEntity living ? ArmorManager.getInstance().getEffectDurationBonus(living) : 1;
        for (GameEffectParameters effectParam: this.weapon.getEffects()) {
            double duration = effectParam.durationTicks() * durationBonus;
            victim.applyEffect(effectParam, (int) duration);
        }
    }

    protected void applyElementInteractions(IGameLivingEntity victim) {
        if (victim == null) return;

        victim.forAllTotalElements((victimElement) -> {
            for (Element myElement : this.weapon.getElements()) {
                ChemistryManager.getInstance().applyReaction(victim, victimElement, myElement);
            }
        });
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

    public double getDamage() {
        return damage;
    }

    public double getParticleProgress() {
        return particleProgress;
    }

    public BulletConfig getBulletConfig() {
        return bulletConfig;
    }
}
