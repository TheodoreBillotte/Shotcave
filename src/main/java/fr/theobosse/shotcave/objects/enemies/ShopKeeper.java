package fr.theobosse.shotcave.objects.enemies;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.objects.DamageReason;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ShopKeeper extends Enemy {
    private final String weaponId;

    public ShopKeeper(ConfigurationSection enemyConfig) {
        super(enemyConfig);

        this.weaponId = "EnemyShotgun";
    }

    @Override
    public Entity assignProperties(Entity entity, @Nullable IGame game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
        Entity newEntity = super.assignProperties(entity, game, isBoss, summoner, false);

        DataManager dataManager = new DataManager(newEntity);
        dataManager.setBoolean("is-mad", false);

        if (!(newEntity instanceof Mob mob)) return newEntity;
        this.setSpeed(game, mob, 0);
        return newEntity;
    }

    @Override
    public void damage(@NotNull Damageable hitEntity, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage) {
        super.damage(hitEntity, attacker, amount, reason, damageLocation, isBonusDamage);

        if (attacker instanceof Player && hitEntity instanceof Mob victim) {

            DataManager dataManager = new DataManager(hitEntity);
            dataManager.setBoolean("is-mad", true);
            dataManager.setBoolean("show-hp", true);

            this.setBaseSpeed(null, victim);

            Weapon weapon = Weapon.getWeapon(this.weaponId);
            if (weapon != null && victim.getEquipment() != null)
                victim.getEquipment().setItemInMainHand(weapon.build());
            else {
                if (weapon == null)
                    DebugUtil.warning("ShopKeeper.onDamage: weapon is null");
                if (victim.getEquipment() == null)
                    DebugUtil.warning("ShopKeeper.onDamage: entity does not have equipment");
            }
        }
    }
}
