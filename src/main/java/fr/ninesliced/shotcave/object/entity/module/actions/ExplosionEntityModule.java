package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.object.Explosion;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.DoubleResult;
import fr.ninesliced.shotcave.variables.types.GameEffectParameterListResult;

public class ExplosionEntityModule extends GameEntityModule {
    private DoubleResult range;
    private DoubleResult damage;
    private GameEffectParameterListResult effects;
    private BooleanResult playerFriendly;

    public ExplosionEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.range = section.getDouble("range", 5.0);
        this.damage = section.getDouble("damage", 15.0);
        this.playerFriendly = section.getBoolean("player-friendly", true);
        this.effects = section.getGameEffectParameterList("effects");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        Explosion explosion = new Explosion(event.getGame(), event.getGameEntity(), range.get(variablesPackage), damage.get(variablesPackage), playerFriendly.get(variablesPackage), effects.get(variablesPackage));
        explosion.spawn();
    }
}
