package fr.theobosse.shotcave.api.chemistry;

import fr.theobosse.shotcave.api.object.entity.IGameConfigurableEntity;
import org.bukkit.configuration.ConfigurationSection;

public abstract class ReactionConsequence {
    private final ConfigurationSection config;

    public ReactionConsequence(ConfigurationSection config) {
        this.config = config;
    }
    public abstract void onReact(IGameConfigurableEntity gameEntity);
}
