package fr.theobosse.shotcave.objects.weapons;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.api.objects.ExtraDamageInfo;
import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.objects.entities.GameLivingEntity;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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
    protected double getArmorDamageBoost(LivingEntity shooter) {
        return Armor.getBulletDamage(shooter);
    }
}
