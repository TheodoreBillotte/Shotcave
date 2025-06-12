package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.manager.BulletManager;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class RemoveModule extends GameAction {

    public RemoveModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {}

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        switch (object) {
            case IGameEntity entity -> entity.remove();
            case IBullet bullet -> BulletManager.getInstance().removeBullet(bullet);
            case ILootCrate lootCrate -> lootCrate.remove();
            case null, default -> {
                // Handle other types of modular objects if necessary
                // For now, we do nothing
            }
        }
    }
}
