package fr.theobosse.shotcave.loot.loot_entries;

import fr.theobosse.shotcave.objects.Armor;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class LootEntryArmor extends LootEntryCollectibleItem {
    private final String armorType;

    public LootEntryArmor(ConfigurationSection config) {
        super(config);
        this.armorType = config.getString("armor-type", "RookieChestplate");
    }

    public ItemStack getItemStack() {
        Armor armor = Armor.getArmor(this.armorType);
        if (armor == null) {
            LoggerUtil.warning("LootEntryArmor.getItemStack: armor of type '" + this.armorType + "' is null. Returning null.");
            return null;
        }
        return armor.build(); // /!\ may be null
    }
}
