package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class RemoveEntityModule extends GameAction {
    private boolean remove;

    public RemoveEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        this.remove = section.getBoolean("remove", true);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!remove)
            return;
        if (object instanceof IGameEntity entity)
            entity.remove();
        else if (object instanceof IBullet bullet)
            BulletManager.getInstance().removeBullet(bullet);
    }
}
