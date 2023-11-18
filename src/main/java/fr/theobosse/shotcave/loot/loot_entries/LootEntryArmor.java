package fr.theobosse.shotcave.loot.loot_entries;

import fr.theobosse.shotcave.ArmorManager;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import fr.theobosse.shotcave.api.manager.WeaponConfigManager;
import fr.theobosse.shotcave.objects.armor.Armor;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.tools.ItemBuilder;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class LootEntryArmor extends LootEntryCollectibleItem {
    private final Armor armor;

    public LootEntryArmor(ConfigurationSection config) {
        super(config);

        String armorType = config.getString("armor-type", "[null]");
        Armor a = ArmorManager.getArmor(armorType);
        if (a == null) {
            LoggerUtil.warning("LootEntryArmor.getItemStack: armor of type '" + armorType + "' is null.");
        }
        this.armor = a;
    }

    public ItemStack getItemStack() {
        if (this.armor == null)
            return null;
        return this.armor.build(); // /!\ may be null
    }
}
