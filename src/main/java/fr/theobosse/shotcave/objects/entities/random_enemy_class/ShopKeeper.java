package fr.theobosse.shotcave.objects.entities.random_enemy_class;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.objects.DamageReason;
import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.errors.NotAGameEntityException;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.DataManager;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ShopKeeper extends MobConfig {
    private final String weaponId;

    public ShopKeeper(ConfigurationSection enemyConfig) {
        super(enemyConfig);

        this.weaponId = "EnemyShotgun";
    }

    @Override
    public IGameEntity assignProperties(Entity entity, @Nullable IGame game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
        IGameEntity newEntity = null;
        try {
            newEntity = super.assignProperties(entity, game, isBoss, summoner, false);
            newEntity.data.setBoolean("is-mad", false);

            ((GameLivingEntity) newEntity).setSpeed(0);
            return newEntity;
        } catch (NotAGameEntityException e) {
            throw new RuntimeException(e);
        }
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
                    LoggerUtil.warning("ShopKeeper.onDamage: weapon is null");
                if (victim.getEquipment() == null)
                    LoggerUtil.warning("ShopKeeper.onDamage: entity does not have equipment");
            }
        }
    }
}
