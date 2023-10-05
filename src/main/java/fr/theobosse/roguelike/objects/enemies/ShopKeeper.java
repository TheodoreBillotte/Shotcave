package fr.theobosse.roguelike.objects.enemies;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.DamageReason;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ShopKeeper extends Enemy {
    private String weaponId;

    public ShopKeeper(ConfigurationSection enemyConfig) {
        super(enemyConfig);

        this.weaponId = "EnemyShotgun";
    }

    @Override
    public Entity assignProperties(Entity entity, @Nullable Game game, boolean isBoss, @Nullable LivingEntity summoner, boolean isImportant) {
        Entity newEntity = super.assignProperties(entity, game, isBoss, summoner, false);

        DataManager dataManager = new DataManager(newEntity);
        dataManager.setBoolean("is-mad", false);

        if (!(newEntity instanceof Mob mob)) return newEntity;
        this.setSpeed(game, mob, 0);
        return newEntity;
    }

    @Override
    public void onDamage(@NotNull Damageable hitEntity, @Nullable Entity attacker, double amount, DamageReason reason, Location damageLocation, boolean isBonusDamage) {
        super.onDamage(hitEntity, attacker, amount, reason, damageLocation, isBonusDamage);

        if (attacker instanceof Player player && hitEntity instanceof Mob victim) {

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
