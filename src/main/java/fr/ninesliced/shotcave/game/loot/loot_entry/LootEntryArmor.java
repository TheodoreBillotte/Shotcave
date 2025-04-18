package fr.ninesliced.shotcave.game.loot.loot_entry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.object.armor.Armor;
import fr.ninesliced.shotcave.tool.LoggerUtil;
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
        Armor armor = ArmorManager.getInstance().getArmor(armorType);
        if (armor == null) {
            LoggerUtil.warning("LootEntryArmor.getItemStack: armor of type '" + armorType + "' is null.");
            return null;
        }
        return armor.build(game).getItem();
    }

    @Override
    public ArrayList<IGameEntity> dropItems(IGame game, Location location, boolean showNameTags) {
        ArrayList<IGameEntity> drops = new ArrayList<>();
        ItemStack itemStack = getItemStack(game);
        drops.add(CollectibleManager.getInstance().dropArmorItem(game, location, itemStack, showNameTags));
        return drops;
    }
}
