package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.IGameObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.object.weapon.config.Gun;
import fr.ninesliced.shotcave.object.weapon.config.LaserGun;
import fr.ninesliced.shotcave.tool.GameMath;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;
import fr.ninesliced.shotcave.variables.types.GunResult;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.Vector3fResult;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Mob;
import org.joml.Vector3f;

public class SphericalShootEntityModule extends GameAction {
    private GunResult weapon = null;
    private DoubleResult range;
    private IntResult rays;
    private Vector3fResult offset;

    public SphericalShootEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.weapon = section.getGun("weapon");
        this.range = section.getDouble("range", 10.0d);
        this.rays = section.getInt("rays", 8);
        this.offset = section.getVector3f("offset");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        Location location;
        IGameEntity shooter;

        if (event instanceof GameEntityEvent entityEvent) {
            if (entityEvent.getGameEntity().getEntity() instanceof Mob mob)
                location = mob.getEyeLocation();
            else
                location = entityEvent.getGameEntity().getEntity().getLocation();
            shooter = entityEvent.getGameEntity();
        } else if (event instanceof GameBulletEvent bulletEvent) {
            location = bulletEvent.getBullet().getLocation();
            shooter = bulletEvent.getBullet().getShooter();
        } else
            return;

        Gun gun = (Gun) weapon.get(variablesPackage);
        if (gun == null)
            return;

        IGunObject weapon = (IGunObject) gun.build(event.getGame(), false);

        Vector3f offset = this.offset.get(variablesPackage);
        double range;

        if (gun instanceof LaserGun laserGun)
            range = laserGun.getRange();
        else
            range = this.range.get(variablesPackage);

        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(location, range);
        if (target == null)
            return;

        double rays = this.rays.get(variablesPackage);
        location = location.clone().add(offset.x, offset.y, offset.z);
        GameMath math = new GameMath(event.getGame());

        for (int i = 0; i < rays; i++) {
            weapon.shoot(shooter, location, math.gaussianVector());
        }
    }
}
