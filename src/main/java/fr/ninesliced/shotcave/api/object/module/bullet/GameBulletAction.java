package fr.ninesliced.shotcave.api.object.module.bullet;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;

public abstract class GameBulletAction extends GameAction {
    public GameBulletAction(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage) {
        if (event instanceof GameBulletEvent gameBulletEvent)
            this.action(gameBulletEvent, variablesPackage);
    }

    public void action(GameBulletEvent event, VariablesPackage variablesPackage) {}
}
