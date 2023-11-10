package fr.theobosse.shotcave.loot.loot_entries;

import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class LootEntryWeapon extends LootEntryCollectibleItem {
    private final String weaponType;

    public LootEntryWeapon(ConfigurationSection config) {
        super(config);
        this.weaponType = config.getString("weapon-type", "Darter");
    }

    public ItemStack getItemStack() {
        Weapon weapon = WeaponConfigManager.getWeapon(this.weaponType);
        if (weapon == null) {
            LoggerUtil.warning("LootEntryWeapon.getItemStack: weapon of type '" + this.weaponType + "' is null. Returning null.");
            return null;
        }
        return weapon.build(); // /!\ may be null
    }
}
