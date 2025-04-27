package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Slime;

public class SizeEntityModule extends GameAction {

    private IntResult size;

    public SizeEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.size = section.getInt("size", 1);
    }

    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof IGameEntity gameEntity))
            return;

        Entity entity = gameEntity.getEntity();
        if (entity instanceof Slime slime)
            slime.setSize(size.get(variablesPackage));
        if (entity instanceof Phantom phantom)
            phantom.setSize(size.get(variablesPackage));
    }
}
