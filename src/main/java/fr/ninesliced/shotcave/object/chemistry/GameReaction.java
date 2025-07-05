package fr.ninesliced.shotcave.object.chemistry;

import fr.ninesliced.shotcave.api.object.chemistry.IGameReaction;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReactionObject;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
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
    public void trigger(IGameConfigurableEntity entity, IGameEntity source, String base, String reactant) {
        new GameReactionObject(entity, source, this, base, reactant);
    }

    @Override
    public ConfigurationSection getSection() {
        return this.section;
    }
}
