package fr.theobosse.shotcave.game.loot.loot_entry;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.manager.ArmorManager;
import fr.theobosse.shotcave.object.armor.Armor;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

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

    @Override
    public ItemStack getItemStack(IGame game) {
        if (this.armor == null)
            return null;
        return this.armor.build(); // /!\ may be null
    }
}
