package fr.bytebroth.shotcave.game.loot.loot_entry;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.manager.CollectibleManager;
import fr.bytebroth.shotcave.api.object.entity.IGameEntity;
import fr.bytebroth.shotcave.manager.ArmorManager;
import fr.bytebroth.shotcave.object.armor.Armor;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class LootEntryArmor extends LootEntryCollectibleItem {
    private final String armorType;

    public LootEntryArmor(ConfigurationSection config) {
        super(config, "armor");

        this.armorType = config.getString("armor-type", "[null]");
    }

    @Override
    public ItemStack getItemStack(IGame game) {
        Armor armor = ArmorManager.getArmor(armorType);
        if (armor == null) {
            LoggerUtil.warning("LootEntryArmor.getItemStack: armor of type '" + armorType + "' is null.");
            return null;
        }
        return armor.build();
    }

    @Override
    public ArrayList<IGameEntity> dropItems(IGame game, Location location, boolean showNameTags) {
        ArrayList<IGameEntity> drops = new ArrayList<>();
        ItemStack itemStack = getItemStack(game);
        drops.add(CollectibleManager.dropArmorItem(game, location, itemStack, showNameTags));
        return drops;
    }
}
