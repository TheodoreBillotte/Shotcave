package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.DoubleResult;

public class SpeedEntityModule extends GameAction {
    private DoubleResult speed;

    public SpeedEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.speed = section.getDouble("speed", 1);
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        double speedValue = speed.get(variablesPackage);

        if (object instanceof IGameLivingEntity livingEntity)
            livingEntity.setSpeed(speedValue);
        else if (object instanceof IBullet bullet)
//            bullet.setSpeed(speedValue);
            return;
        else if (object instanceof IArmorObject armor)
//            armor.setSpeed(speedValue);
            return;
        else if (object instanceof IWeaponObject weapon)
//            weapon.setSpeed(speedValue);
            return;
    }
}
