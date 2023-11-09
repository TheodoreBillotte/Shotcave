package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tools.GameMath;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mob;

public class ShootEntityModule extends GameEntityUpdateModule {
    private RaycastGun weapon = null;
    private int cooldown = 0;
    private double spread = 0;
    private double range = 0;

    public ShootEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        Weapon wp = WeaponConfigManager.getWeapon(getSection().getString("shoot"));
        if (wp instanceof RaycastGun gun) {
            this.weapon = gun;
        }

        if (weapon == null) {
            LoggerUtil.warning("Weapon " + getSection().getString("shoot") + " not found");
        } else {
            this.cooldown = weapon.getCooldown();
            this.spread = weapon.getSpread();
            this.range = weapon.getRange();
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (weapon == null) return;
        if (gameEntity.getEntity().getTicksLived() % Math.max(1, cooldown) != 0) return;
        if (!(gameEntity.getEntity() instanceof Mob mob)) return;

        Location dartLocation = mob.getLocation().clone();
        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(mob, range);
        if (target == null) return;

        dartLocation = GameUtil.getLocationPointingAt(dartLocation, target.getEntity());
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
