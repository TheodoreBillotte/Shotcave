package fr.ninesliced.shotcave.api.event.chemistry;

import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.manager.ChemistryManager;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public record GameEffectParameter(IGameEffect effect, int duration) {
    public GameEffectParameter(ConfigurationSection section) {
        this(
            ChemistryManager.getInstance().getEffect(section.getString("effect")),
            section.getInt("duration", 0)
        );
    }

    public static List<GameEffectParameter> buildList(ConfigurationSection section) {
        if (section == null) {
            return List.of();
        }
        return section.getKeys(false).stream().filter(section::isConfigurationSection)
            .map(key -> new GameEffectParameter(section.getConfigurationSection(key)))
            .toList();
    }
}
