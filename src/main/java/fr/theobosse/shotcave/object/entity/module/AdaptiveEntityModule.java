package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

public class AdaptiveEntityModule extends GameEntityModule {

    private double hp;
    private double damage;
    private double speed;

    public AdaptiveEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.hp = section.getInt("hp", 0);
        this.damage = section.getInt("damage", 0);
        this.speed = section.getDouble("speed", 0);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity() instanceof IGameLivingEntity living))
            return;

        int playerMultiplicator = living.getGame().getPlayers().size() - 1;

        living.setHealth(living.getHealth() + (living.getHealth() * hp / 100 * playerMultiplicator));
        living.setMaxHealth(living.getMaxHealth() + (living.getMaxHealth() * hp / 100 * playerMultiplicator));
        living.setDamage(living.getDamage() + (living.getDamage() * damage / 100 * playerMultiplicator));
        living.setSpeed(living.getSpeed() + (living.getSpeed() * speed / 100 * playerMultiplicator));
        living.updateName();
    }
}
