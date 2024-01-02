package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.DoubleResult;

public class AdaptiveEntityModule extends GameEntityModule {

    private DoubleResult hp;
    private DoubleResult damage;
    private DoubleResult speed;

    public AdaptiveEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.hp = section.getDouble("hp", 0);
        this.damage = section.getDouble("damage", 0);
        this.speed = section.getDouble("speed", 0);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity living))
            return;

        int playerMultiplicator = living.getGame().getPlayers().size() - 1;

        double hp = this.hp.get(variablesPackage);
        double damage = this.damage.get(variablesPackage);
        double speed = this.speed.get(variablesPackage);

        living.setMaxHealth(living.getMaxHealth() + (living.getMaxHealth() * hp / 100 * playerMultiplicator));
        living.setHealth(living.getHealth() + (living.getHealth() * hp / 100 * playerMultiplicator));

        living.setDamage(living.getDamage() + (living.getDamage() * damage / 100 * playerMultiplicator));
        living.setSpeed(living.getSpeed() + (living.getSpeed() * speed / 100 * playerMultiplicator));
        living.updateName();
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}
