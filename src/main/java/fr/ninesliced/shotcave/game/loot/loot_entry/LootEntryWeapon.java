package fr.ninesliced.shotcave.game.loot.loot_entry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;

public class LootEntryWeapon extends LootEntryCollectibleItem {
    private final String weaponType;

    public LootEntryWeapon(ConfigurationSection config) {
        super(config);
        this.weaponType = config.getString("weapon-type", "Darter");
    }

    @Nullable
    @Override
    public ItemStack getItemStack(IGame game) {
        IWeapon weapon = WeaponConfigManager.getInstance().getWeapon(this.weaponType);
        if (weapon == null) {
            LoggerUtil.warning("LootEntryWeapon.getItemStack: weapon of type '" + this.weaponType + "' is null. Returning null.");
            return null;
        }
        return weapon.build(game, true).getItem(); // /!\ may be null
    }
}
