package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;

public class ShootEntityModule extends GameEntityUpdateModule {
    private final RaycastGun weapon;
    private final int cooldown;
    private final double spread;
    private final double range;

    public ShootEntityModule(ConfigurationSection section) {
        super(section);
        Weapon wp = WeaponConfigManager.getWeapon(section.getString("shoot"));
        if (wp instanceof RaycastGun gun) {
            this.weapon = gun;
        } else {
            this.weapon = null;
        }

        if (weapon == null) {
            LoggerUtil.warning("Weapon " + section.getString("shoot") + " not found");
            this.cooldown = 0;
            this.spread = 0;
            this.range = 0;
        } else {
            this.cooldown = weapon.getCooldown();
            this.spread = weapon.getSpread();
            this.range = weapon.getRange();
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (weapon == null) return;
        if (gameEntity.getEntity().getTicksLived() % cooldown != 0) return;
        if (!(gameEntity.getEntity() instanceof Mob mob)) return;

        Location dartLocation = mob.getLocation().clone();
        Entity target = GameUtil.getNearestAttackableAlly(mob, range).getEntity();
        if (target == null) return;

        dartLocation = GameUtil.getLocationPointingAt(dartLocation, target);
        float pitch = dartLocation.getPitch() + ((float) GameMath.randDouble(-spread, spread));
        dartLocation.setPitch(GameMath.clamp(pitch, -45, 45));
        dartLocation.setYaw(dartLocation.getYaw() + (float) GameMath.randDouble(-spread, spread));

        gameEntity.getGame().newTravellingBullet(
                dartLocation,
                dartLocation.getDirection(),
                range,
                weapon,
                mob
        );
    }
}
