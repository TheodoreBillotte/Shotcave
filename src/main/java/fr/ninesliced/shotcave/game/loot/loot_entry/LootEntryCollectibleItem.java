package fr.ninesliced.shotcave.game.loot.loot_entry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.tool.ItemBuilder;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

public class LootEntryCollectibleItem extends LootEntryCollectible {

    private final ItemBuilder itemBuilder;

    public LootEntryCollectibleItem(ConfigurationSection config) {
        this(config, "item");
    }

    public LootEntryCollectibleItem(ConfigurationSection config, String collectibleId) {
        super(config, collectibleId);

        this.itemBuilder = new ItemBuilder(config);
    }

    @Override
    public ItemStack getItemStack(IGame game) {
        int amount = getRandomAmount(game);
        return this.itemBuilder.setQuantity(amount).getItem();
    }

    @Override
    public ArrayList<IGameEntity> dropItems(IGame game, Location location, boolean showNameTags) {
        ArrayList<IGameEntity> drops = new ArrayList<>();
        ItemStack itemStack = getItemStack(game);
        drops.add(CollectibleManager.getInstance().dropCollectibleItem(game, location, itemStack, showNameTags));
        return drops;
    }
}
