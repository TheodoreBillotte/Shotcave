package fr.theobosse.shotcave.api.chemistry;

import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.theobosse.shotcave.tool.GameMath;
import org.bukkit.configuration.ConfigurationSection;

public abstract class ReactionConsequence {
    private final ConfigurationSection config;
    private final double probability;

    public ReactionConsequence(ConfigurationSection config) {
        this.config = config;
        this.probability = config.getDouble("probability", 100) / 100.0;
    }

    public void reactRandomly(IGameConfigurableEntity gameEntity) {
        if (gameEntity.getGame().getMath().randDoubleUnit() <= this.probability) {
            this.onReact(gameEntity);
        }
    }

    protected abstract void onReact(IGameConfigurableEntity gameEntity);

    public double getProbability() {
        return probability;
    }

    public ConfigurationSection getConfig() {
        return config;
    }
}
