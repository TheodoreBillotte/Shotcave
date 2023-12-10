package fr.theobosse.shotcave.game.loot.loot_entry;

import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.object.collectible.Collectible;
import fr.theobosse.shotcave.api.manager.CollectibleManager;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

abstract class LootEntryCollectible extends LootEntry {
    private final Collectible collectible;

    public LootEntryCollectible(ConfigurationSection config, String collectibleId) {
        super(config);

        assert CollectibleManager.collectibles.containsKey(collectibleId);
        this.collectible = CollectibleManager.collectibles.get(collectibleId);
    }

    @Override
    public ItemStack getItemStack(IGame game) {
        int amount = this.getRandomAmount(game);
        return this.collectible.getItemStack(amount);
    }

    @Override
    public ArrayList<Item> dropItems(IGame game, Location location, boolean showNametags) {
        ArrayList<Item> drops = new ArrayList<>();
        drops.add(
            this.collectible.dropItem(game, location, this.getRandomAmount(game), showNametags)
        );
        return drops;
    }
}
