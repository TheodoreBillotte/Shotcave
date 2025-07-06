package fr.ninesliced.shotcave.object.chemistry;

import org.bukkit.configuration.ConfigurationSection;

import java.util.Map;

public record ReactionReactant(String base, String reactant, boolean reciprocal) {
    public ReactionReactant(ConfigurationSection section) {
        this(
            section.getString("base"),
            section.getString("reactant"),
            section.getBoolean("reciprocal", false)
        );
    }

    public ReactionReactant(Map<?, ?> map) {
        this(
                (String) map.get("base"),
                (String) map.get("reactant"),
                map.containsKey("reciprocal") && (boolean) map.get("reciprocal")
        );
    }
}
