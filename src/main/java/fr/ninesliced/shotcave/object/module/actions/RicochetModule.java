package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.WeaponConfigManager;
import fr.ninesliced.shotcave.object.Ricochet;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.*;

public class RicochetModule extends GameAction {

    private IntResult ricochets;
    private IntResult range;
    private DoubleResult particleSpacing;
    private BooleanResult excludeSource;
    private DoubleResult damage;
    private GameEntityResult victim;

    public RicochetModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.ricochets = section.getInt("ricochets", 1);
        this.range = section.getInt("range", 0);
        this.particleSpacing = section.getDouble("particle-spacing", 0.1);
        this.excludeSource = section.getBoolean("exclude-source", false);
        this.damage = section.getDouble("damage", 0);
        this.victim = section.getGameEntity("victim");
    }

    @Override
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        IGameEntity damager;
        IWeaponObject weapon;
        if (object instanceof IBullet bullet) {
            damager = bullet.getShooter();
            weapon = bullet.getWeapon();
        } else if (event instanceof GameEntityEvent entityEvent) {
            damager = entityEvent.getGameEntity();
            if (!(damager instanceof IGameLivingEntity damagerEntity))
                return;

            weapon = WeaponConfigManager.getInstance().getWeapon(damagerEntity);
        } else return;

        IGameEntity victim = this.victim.get(event.getGame(), variablesPackage);
        if (victim == null)
            victim = damager;

        if (!(victim instanceof IGameLivingEntity victimEntity))
            return;

        Ricochet ricochet = new Ricochet(
                weapon,
                ricochets.get(variablesPackage),
                range.get(variablesPackage),
                damage.get(variablesPackage),
                particleSpacing.get(variablesPackage),
                excludeSource.get(variablesPackage)
        );

        ricochet.spawn(damager, victimEntity, victim.getEntity().getLocation());
    }
}
