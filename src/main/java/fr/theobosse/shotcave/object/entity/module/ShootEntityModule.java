package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.manager.WeaponConfigManager;
import fr.theobosse.shotcave.object.weapon.Gun;
import fr.theobosse.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mob;

public class ShootEntityModule extends GameEntityUpdateModule {
    protected Gun weapon = null;
    private int cooldown = 0;
    private double range = 0;

    public ShootEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        IWeapon wp = WeaponConfigManager.getWeaponStatic(getSection().getString("shoot"));
        if (wp instanceof Gun gun) {
            this.weapon = gun;
        }

        if (weapon == null) {
            LoggerUtil.warning("The gun " + getSection().getString("shoot") + " was not found");
        } else {
            this.cooldown = weapon.getCooldown();
            this.range = (weapon instanceof RaycastGun ray) ? ray.getRange() : getSection().getDouble("range", 10.0d);
        }
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        if (weapon == null) return;
        if (gameEntity.getEntity().getTicksLived() % Math.max(1, cooldown) != 0) return;
        if (!(gameEntity.getEntity() instanceof Mob mob)) return;

        IGameLivingEntity target = GameUtil.getNearestAttackableAlly(mob, range);
        if (target == null) return;

        weapon.shoot(mob);
    }
}
