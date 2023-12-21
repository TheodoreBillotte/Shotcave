package fr.theobosse.shotcave.object.weapon;

import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.manager.EntityManager;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/**
 * Close-range weapon that can deals damage through direct
 */
public class MeleeWeapon extends Weapon {
    public MeleeWeapon(ConfigurationSection config) {
        super(config);
    }

    public ItemStack build() {
        ItemStack itemStack = super.build();
        ConfigurationSection itemSection = this.getConfigSection().getConfigurationSection("item");
        if (itemSection == null) {
            LoggerUtil.warning("MeleeWeapon.build: config section for '" + this.getId() + "' has null item section, please create it or verify if it is valid");
            return null;
        }

        return itemStack;
    }

//    @Override
//    public void onMeleeAttack(@NotNull Player damager, @Nullable Damageable victim, double damage) {
//
//    }

    @Override
    protected DamageReason getMeleeDamageReason() {
        return DamageReason.MELEE;
    }

    @Override
    public int getMeleeCooldown() {
        return getCooldown();
    }

    @Override
    public void hit(LivingEntity damager, Damageable victim, Location hitLocation) {
        // Do nothing, damage is dealt in onMeleeAttack
        assert true;
    }

    @Override
    public void onMeleeAttack(@NotNull Player player, @Nullable Damageable victim, double damage) {
        super.onMeleeAttack(player, victim, damage);

        IGameEntity gameEntity = ShotcaveGameManager.getGameEntityStatic(victim);
        if (!(gameEntity instanceof IGameLivingEntity gameLivingEntity))
            return;

        this.applyEffectsToVictim(ShotcaveGameManager.getGameLivingEntityStatic(player), gameLivingEntity);
    }

    @Override
    protected double getArmorDamageBoost(LivingEntity shooter) {
        return ArmorManager.getMeleeDamage(shooter);
    }
}
