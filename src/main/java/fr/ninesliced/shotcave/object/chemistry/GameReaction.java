package fr.ninesliced.shotcave.object.chemistry;

import fr.ninesliced.shotcave.api.object.chemistry.IGameReaction;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class GameReaction extends ModuleContainer implements IGameReaction {
    private final ConfigurationSection section;
    private final List<String> reactants;

    public GameReaction(ConfigurationSection section) {
        this.section = section;

        this.reactants = section.getStringList("reactants");
    }

    @Override
    public String getId() {
        return section.getName();
    }

    @Override
    public List<String> getReactants() {
        return this.reactants;
    }

    @Override
    public void trigger(IGameEntity entity) {

    }

    @Override
    public ConfigurationSection getSection() {
        return this.section;
    }
}
