package fr.ninesliced.shotcave.object.weapon.config;

import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.object.weapon.object.MeleeWeaponObject;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

/**
 * Close-range weapon that can deals damage through direct
 */
public class MeleeWeapon extends Weapon {
    public MeleeWeapon(ConfigurationSection config) {
        super(config);
    }

    public IWeaponObject build(IGame game) {
        IWeaponObject itemStack = super.build(game, true);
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
    public DamageReason getMeleeDamageReason() {
        return DamageReason.MELEE;
    }

    @Override
    public IWeaponObject getWeaponObjectInstance(IGame game, ItemStack itemStack) {
        return new MeleeWeaponObject(game, this, itemStack);
    }

    @Override
    public int getMeleeCooldown() {
        return getCooldown();
    }

    @Override
    public double getArmorDamageBoost(IGameLivingEntity shooter) {
        return ArmorManager.getInstance().getMeleeDamage(shooter);
    }
}
