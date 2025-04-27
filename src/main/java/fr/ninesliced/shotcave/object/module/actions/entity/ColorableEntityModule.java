package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.bullet.GameBulletEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DyeColorResult;
import org.bukkit.entity.Entity;
import org.bukkit.material.Colorable;

public class ColorableEntityModule extends GameAction {

    private DyeColorResult color;

    public ColorableEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.color = section.getDyeColor("color");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (color == null)
            return;

        IGameEntity gameEntity;
        if (event instanceof GameEntityEvent entityEvent)
            gameEntity = entityEvent.getGameEntity();
        else if (event instanceof GameBulletEvent bulletEvent)
            gameEntity = bulletEvent.getBullet().getShooter();
        else return;

        Entity entity = gameEntity.getEntity();
        if (entity instanceof Colorable colorable)
            colorable.setColor(color.get(variablesPackage));
    }
}
