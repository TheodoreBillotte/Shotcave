package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.ItemBuilder;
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
            DebugUtil.warning("MeleeWeapon.build: config section for '" + this.getId() + "' has null item section, please create it or verify if it is valid");
            return null;
        }

        ItemBuilder itemBuilder = new ItemBuilder(itemSection);

        return itemStack;
    }

    public void onMeleeAttack(@NotNull Player player, @Nullable Entity victim) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (player.getCooldown(itemStack.getType()) > 0) {
            return;
        }

        player.setCooldown(itemStack.getType(), (int) Math.max(getCooldown() * (1 - Armor.getAttackSpeedIncrease(player) / 100), 0));

        // Apply effects
        Enemy enemy = Enemy.getEnemy(victim);
        if (enemy != null) {
            this.applyEffects(enemy, victim);
        }
    }

    @Override
    public void onHit(LivingEntity shooter, Damageable victim, Location hitLocation) {
        // TODO
    }

    @Override
    protected double getArmorDamageBoost(LivingEntity shooter) {
        return Armor.getBulletDamage(shooter);
    }
}
