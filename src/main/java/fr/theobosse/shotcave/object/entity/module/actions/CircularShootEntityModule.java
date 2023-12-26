package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.object.weapons.IGun;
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
import fr.theobosse.shotcave.variables.types.*;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mob;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3f;

public class CircularShootEntityModule extends GameEntityModule {
    private GunResult weapon = null;
    private DoubleResult range;
    private IntResult rays;
    private Vector3fResult offset;

    public CircularShootEntityModule(ConfigurationContext section) {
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
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof Mob mob)) return;

        Gun gun = (Gun) weapon.get(variablesPackage);
        if (gun == null)
            return;
        Vector3f offset = this.offset.get(variablesPackage);
        double range;
        if (gun instanceof RaycastGun raycastGun)
            range = raycastGun.getRange();
        else
            range = this.range.get(variablesPackage);

        Location mobLocation = mob.getLocation().clone();
        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(mob, range);
        if (target == null) return;
        mobLocation.add(offset.x, offset.y, offset.z);
        double step = Math.PI * 2 / rays.get(variablesPackage);

        Location shootLocation = mob.getEyeLocation().clone().add(offset.x, offset.y, offset.z);

        for (double angle = 0; angle < Math.PI * 2; angle += step) {
            Vector shootDirection = new Vector(Math.cos(angle), 0, Math.sin(angle));
            gun.shoot(event.getGameEntity(), shootLocation, shootDirection);
        }
    }
}
