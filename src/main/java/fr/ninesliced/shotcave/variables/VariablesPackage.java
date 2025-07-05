package fr.ninesliced.shotcave.variables;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;
import fr.ninesliced.shotcave.api.object.chemistry.IGameReactionObject;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class VariablesPackage {

    private final List<ContextVariables> globalVariables;
    private final Stack<ContextVariables> localVariables;

    public VariablesPackage() {
        this.globalVariables = new ArrayList<>();
        this.localVariables = new Stack<>();
    }

    public VariablesPackage(VariablesPackage variablesPackage) {
        this.globalVariables = new ArrayList<>(variablesPackage.globalVariables);
        this.localVariables = new Stack<>();
        localVariables.addAll(variablesPackage.localVariables.stream().map(ContextVariables::clone).toList());
    }

    public VariablesPackage(IGameEntity entity) {
        this.globalVariables = new ArrayList<>();
        this.localVariables = new Stack<>();
        this.globalVariables.add(entity.getContextVariables());
        this.globalVariables.add(entity.getGame().getContextVariables());
    }

    public VariablesPackage(IGame game) {
        this.globalVariables = new ArrayList<>();
        this.localVariables = new Stack<>();
        this.globalVariables.add(game.getContextVariables());
    }

    public VariablesPackage(IBullet bullet) {
        this.globalVariables = new ArrayList<>();
        this.localVariables = new Stack<>();
        this.globalVariables.add(bullet.getContextVariables());
        this.globalVariables.add(bullet.getGame().getContextVariables());

        ContextVariables contextVariables = new ContextVariables();
        bullet.getShooter().setVariables(contextVariables, "shooter");
        this.globalVariables.add(contextVariables);
    }

    public VariablesPackage(ILootCrate lootCrate) {
        this.globalVariables = new ArrayList<>();
        this.localVariables = new Stack<>();
        this.globalVariables.add(lootCrate.getContextVariables());
        this.globalVariables.add(lootCrate.getGame().getContextVariables());
    }

    public VariablesPackage(IGameEffectObject effectObject) {
        this.globalVariables = new ArrayList<>();
        this.localVariables = new Stack<>();
        this.globalVariables.add(effectObject.getContextVariables());
        this.globalVariables.add(effectObject.getGame().getContextVariables());

        ContextVariables contextVariables = new ContextVariables();
        effectObject.getEntity().setVariables(contextVariables, "entity");
        effectObject.getSource().setVariables(contextVariables, "source");
        this.globalVariables.add(contextVariables);
    }

    public VariablesPackage(IGameReactionObject reactionObject) {
        this.globalVariables = new ArrayList<>();
        this.localVariables = new Stack<>();
        this.globalVariables.add(reactionObject.getContextVariables());
        this.globalVariables.add(reactionObject.getGame().getContextVariables());

        ContextVariables contextVariables = new ContextVariables();
        reactionObject.getEntity().setVariables(contextVariables, "entity");
        reactionObject.getSource().setVariables(contextVariables, "source");
        this.globalVariables.add(contextVariables);
    }

    public void pushGlobalVariable(ContextVariables variable) {
        this.globalVariables.add(variable);
    }

    public void pushLocalVariable(ContextVariables variable) {
        this.localVariables.add(variable);
    }

    public void addLocalVariables(VariablesPackage variablesPackage) {
        this.localVariables.addAll(variablesPackage.localVariables);
    }

    public ContextVariables popLocalVariable() {
        return this.localVariables.pop();
    }

    @Nullable
    public VariableValue getValue(String variable) {
        for (ContextVariables contextVariables : this.localVariables) {
            VariableValue value = contextVariables.getValue(variable);
            if (value != null)
                return value;
        }

        for (ContextVariables contextVariables : this.globalVariables) {
            VariableValue value = contextVariables.getValue(variable);
            if (value != null)
                return value;
        }
        return null;
    }
}
