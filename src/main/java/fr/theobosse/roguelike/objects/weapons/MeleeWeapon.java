package fr.theobosse.roguelike.objects.weapons;

import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.ItemBuilder;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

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
            DebugUtil.warning("Melee.build: config section for '" + this.getId() + "' has null item section, please create it or verify if it is valid");
            return null;
        }

        ItemBuilder itemBuilder = new ItemBuilder(itemSection);

        if (this.getDamage() != 0) {
            itemBuilder.setDamage(this.getDamage()); // Uniquement pour armes melee
        }
        if (this.getAttackSpeed() != 0) {
            itemBuilder.getLore().add("§6\uD83D\uDDE1 Attack speed : §a" + this.getAttackSpeed());
            itemBuilder.setAttackSpeed(this.getAttackSpeed());
        }

        return itemStack;
    }

    public void onAttack() {

    }
}
