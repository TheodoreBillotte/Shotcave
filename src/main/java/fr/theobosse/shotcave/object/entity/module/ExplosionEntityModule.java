package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.manager.ChemistryManager;
import fr.theobosse.shotcave.object.Explosion;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;

public class ExplosionEntityModule extends GameEntityModule {
    private double range;
    private double damage;
    private ArrayList<GameEffectParameters> effects;
    private boolean playerFriendly;

    public ExplosionEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.range = section.getDouble("range", 5.0);
        this.damage = section.getDouble("damage", 15.0);
        this.playerFriendly = section.getBoolean("player-friendly", false);
        if (section.contains("effects"))
            this.effects = ChemistryManager.buildEffectParameterList(section.getConfigurationSection("effects"));
        else
            this.effects = new ArrayList<>();
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        Explosion explosion = new Explosion(event.getGameEntity(), range, damage, playerFriendly, effects);
        explosion.spawn();
    }
}
