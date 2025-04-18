package fr.ninesliced.shotcave.object.weapon;

import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/**
 * Close-range weapon that can deals damage through direct
 */
public class MeleeWeapon extends Weapon {
    public MeleeWeapon(ConfigurationSection config) {
        super(config);
    }

    public IWeaponObject build(IGame game) {
        IWeaponObject itemStack = super.build(game);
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
    public void hit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        // Do nothing, damage is dealt in onMeleeAttack
        assert true;
    }

    @Override
    public void onMeleeAttack(@NotNull IGameEntity attacker, @Nullable IGameLivingEntity victim, double damage) {
        super.onMeleeAttack(attacker, victim, damage);
        this.applyEffectsToVictim(attacker, victim);
        this.applyElementInteractions(attacker, victim);
    }

    @Override
    protected double getArmorDamageBoost(IGameLivingEntity shooter) {
        return ArmorManager.getInstance().getMeleeDamage(shooter);
    }
}
