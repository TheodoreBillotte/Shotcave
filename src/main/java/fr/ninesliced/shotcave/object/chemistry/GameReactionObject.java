package fr.ninesliced.shotcave.object.chemistry;

import fr.ninesliced.shotcave.api.event.chemistry.GameReactionTriggerEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReaction;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReactionObject;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.object.GameObject;
import fr.ninesliced.shotcave.variables.ContextVariables;
import org.bukkit.Bukkit;

public class GameReactionObject extends GameObject implements IGameReactionObject {
    private final IGameConfigurableEntity entity;
    private final IGameEntity source;
    private final ContextVariables context;
    private final String elementBase;
    private final String elementReactant;
    private final IGameReaction reaction;

    public GameReactionObject(IGameConfigurableEntity entity, IGameEntity source, IGameReaction reaction, String elementBase, String elementReactant) {
        super(entity.getGame());

        this.entity = entity;
        this.source = source;
        this.reaction = reaction;
        this.elementBase = elementBase;
        this.elementReactant = elementReactant;

        this.context = new ContextVariables();
        this.setVariables(this.context, "reaction");

        GameReactionTriggerEvent event = new GameReactionTriggerEvent(this);
        Bukkit.getPluginManager().callEvent(event);
    }

    @Override
    public ContextVariables getContextVariables() {
        return this.context;
    }

    @Override
    public void setVariables(ContextVariables contextVariables, String id) {
        contextVariables.setString(id + "_element_base", this.elementBase);
        contextVariables.setString(id + "_element_reactant", this.elementReactant);
    }

    @Override
    public IGameConfigurableEntity getEntity() {
        return this.entity;
    }

    @Override
    public IGameEntity getSource() {
        return this.source;
    }

    @Override
    public IGameReaction getReaction() {
        return this.reaction;
    }

    @Override
    public String getElementBase() {
        return this.elementBase;
    }

    @Override
    public String getElementReactant() {
        return this.elementReactant;
    }
}
