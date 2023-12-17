package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.manager.ChemistryManager;
import fr.theobosse.shotcave.object.Explosion;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

import java.util.ArrayList;

public class ExplosionEntityModule extends GameEntityModule {
    private double range;
    private double damage;
    private ArrayList<GameEffectParameters> effects;
    private boolean playerFriendly;

    public ExplosionEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.range = getSection().getDouble("range", 5.0);
        this.damage = getSection().getDouble("damage", 15.0);
        this.playerFriendly = getSection().getBoolean("player-friendly", false);
        if (this.getSection().contains("effects"))
            this.effects = ChemistryManager.buildEffectParameterList(this.getSection().getConfigurationSection("effects"));
        else
            this.effects = new ArrayList<>();
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        Entity entity = event.getGameEntity().getEntity();

        Explosion explosion = new Explosion(entity, range, damage, playerFriendly, effects);
        explosion.spawn();
    }
}
