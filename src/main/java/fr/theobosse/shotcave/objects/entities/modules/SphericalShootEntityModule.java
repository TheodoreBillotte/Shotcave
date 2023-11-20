package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.objects.weapons.IWeapon;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.objects.weapons.bullet.RaycastTravellingBullet;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mob;
import org.joml.Vector2i;
import org.joml.Vector3f;

public class SphericalShootEntityModule extends GameEntityUpdateModule {
    private RaycastGun weapon = null;
    private int cooldown = 0;
    private double range;
    private Vector2i rays;
    private Vector3f offset;

    public SphericalShootEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection();
        IWeapon wp = WeaponConfigManager.getWeaponStatic(section.getString("weapon"));

        if (wp instanceof RaycastGun gun) {
            this.weapon = gun;
        }

        if (weapon == null) {
            LoggerUtil.warning("Weapon " + section.getString("weapon") + " not found");
        } else {
            this.cooldown = weapon.getCooldown();
            this.range = weapon.getRange();
        }

        this.rays = ConfigUtils.getRange(section, "rays", 8);
        this.offset = ConfigUtils.getVector3f(section.getConfigurationSection("offset"));
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (weapon == null) return;
        if (gameEntity.getEntity().getTicksLived() % Math.max(1, cooldown) != 0) return;
        if (!(gameEntity.getEntity() instanceof Mob mob)) return;

        GameMath math = new GameMath(gameEntity.getGame());
        Location mobLocation = mob.getLocation().clone();
        mobLocation.add(offset.x, offset.y, offset.z);
        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(mob, range);
        if (target == null) return;
        int rays = math.randint(this.rays);

        for (int i = 0; i < rays; i++) {
            mobLocation.setDirection(math.gaussianVector());
            new RaycastTravellingBullet(
                    mobLocation,
                    mobLocation.getDirection(),
                    range,
                    weapon,
                    mob
            );
        }
    }
}
