package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.weapon.Gun;
import fr.theobosse.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3f;

public class CircularShootEntityModule extends GameEntityUpdateModule {
    private Gun weapon = null;
    private int cooldown;
    private double range;
    private Vector2i rays;
    private Vector3f offset;

    public CircularShootEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        IWeapon wp = WeaponConfigManager.getWeaponStatic(section.getString("weapon"));
        if (wp instanceof Gun gun)
            this.weapon = gun;

        if (weapon == null) {
            LoggerUtil.warning("The Gun " + section.getString("weapon") + " not found");
        } else {
            this.cooldown = weapon.getCooldown();
            this.range = (weapon instanceof RaycastGun ray) ? ray.getRange() : section.getDouble("range", 10.0d);
        }

        this.rays = ConfigUtils.getRangeInt(section, "rays", 8);
        this.offset = ConfigUtils.getVector3f(section.getConfigurationSection("offset"));
    }

    @Override
    public void onUpdate(IGameConfigurableEntity gameEntity, VariablesPackage variablesPackage) {
        if (weapon == null) return;
        if (gameEntity.getEntity().getTicksLived() % Math.max(1, cooldown) != 0) return;
        if (!(gameEntity.getEntity() instanceof Mob mob)) return;

        Location mobLocation = mob.getLocation().clone();
        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(mob, range);
        if (target == null) return;
        mobLocation.add(offset.x, offset.y, offset.z);
        GameMath math = new GameMath(gameEntity.getGame());
        double step = Math.PI * 2 / math.randInt(rays);

        Location shootLocation = mob.getEyeLocation().clone().add(offset.x, offset.y, offset.z);

        for (double angle = 0; angle < Math.PI * 2; angle += step) {
            Vector shootDirection = new Vector(Math.cos(angle), 0, Math.sin(angle));
            weapon.shoot(gameEntity, shootLocation, shootDirection);
        }
    }
}
