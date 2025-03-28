package fr.ninesliced.shotcave.game.loot.loot_entry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.collectible.Collectible;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;

abstract class LootEntryCollectible extends LootEntry {
    private final Collectible collectible;

    public LootEntryCollectible(ConfigurationSection config, String collectibleId) {
        super(config);

        assert CollectibleManager.getInstance().collectibleExists(collectibleId);
        this.collectible = CollectibleManager.getInstance().getCollectible(collectibleId);
    }

    @Override
    public ItemStack getItemStack(IGame game) {
        int amount = this.getRandomAmount(game);
        return this.collectible.getItemStack(amount);
    }

    @Override
    public ArrayList<IGameEntity> dropItems(IGame game, Location location, boolean showNametags) {
        ArrayList<IGameEntity> drops = new ArrayList<>();
        drops.add(
            this.collectible.dropItem(game, location, this.getRandomAmount(game), showNametags)
        );
        return drops;
    }
}
