package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.manager.ChemistryManager;
import fr.theobosse.shotcave.object.Explosion;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.BooleanResult;
import fr.theobosse.shotcave.variables.types.DoubleResult;
import fr.theobosse.shotcave.variables.types.GameEffectParameterListResult;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;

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
        this.playerFriendly = section.getBoolean("player-friendly", false);
        this.effects = section.getGameEffectParameterList("effects");
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        Explosion explosion = new Explosion(event.getGameEntity(), range.get(variablesPackage), damage.get(variablesPackage), playerFriendly.get(variablesPackage), effects.get(variablesPackage));
        explosion.spawn();
    }
}
