package fr.ninesliced.shotcave.game.loot.loot_entry;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.loots.ILootEntry;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.manager.EntityManager;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.GameMath;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2d;

import java.util.ArrayList;
import java.util.Random;

abstract class LootEntry implements ILootEntry {

    private final double probability;
    private final int weight;

    private final double minAmount;
    private final double maxAmount;
    private final double amountGrow;


    public LootEntry(ConfigurationSection config) {
        this.probability = config.getDouble("probability", 0.0) / 100.0;
        this.weight = config.getInt("weight", 0);

        Vector2d amounts = ConfigUtils.getRangeDouble(config, "amount", 1);
        this.minAmount = amounts.x;
        this.maxAmount = amounts.y;
        this.amountGrow = config.getDouble("amount-grow", 0d);
    }

    @Override
    public abstract ItemStack getItemStack(IGame game);

    @Override
    public ArrayList<IGameEntity> dropItems(IGame game, Location location, boolean showNametags) {
        ArrayList<IGameEntity> drops = new ArrayList<>();

        assert location.getWorld() != null;
        ItemStack itemStack = this.getItemStack(game);
        Item item = location.getWorld().dropItem(location, itemStack);
        item.setGlowing(true);
        item.teleport(location.clone().add(0.5, 0.5, 0.5));
        IGameEntity gameItem = EntityManager.getInstance().getGameEntity(item, game);

        drops.add(gameItem);
        return drops;
    }


    @Override
    public int getRandomAmount(IGame game) {
        if (game == null) {
            return new GameMath(new Random()).getRandomIntAmount(this.getMinAmount(), this.getMaxAmount());
        }

        return new GameMath(game.getRandom()).getRandomIntAmount(
                this.getMinAmount() + this.getAmountGrow() * (game.getPlayers().size() - 1),
                this.getMaxAmount() + this.getAmountGrow() * (game.getPlayers().size() - 1)
        );
    }

    public double getMaxAmount() {
        return maxAmount;
    }

    public double getMinAmount() {
        return minAmount;
    }
    public double getAmountGrow() {
        return amountGrow;
    }

    public double getProbability() {
        return probability;
    }

    public int getWeight() {
        return weight;
    }
}


