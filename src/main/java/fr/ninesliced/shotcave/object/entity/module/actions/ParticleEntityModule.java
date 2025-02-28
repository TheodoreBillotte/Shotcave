package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.IntResult;
import fr.ninesliced.shotcave.variables.types.ParticleResult;
import fr.ninesliced.shotcave.variables.types.Vector3fResult;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.joml.Vector3f;

public class ParticleEntityModule extends GameEntityUpdateModule {
    private ParticleResult particle;
    private Vector3fResult location;
    private Vector3fResult offset;
    private IntResult extra;
    private IntResult count;

    public ParticleEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.particle = section.getParticle("type", Particle.FLAME);
        this.count = section.getInt("count", 5);
        this.location = section.getVector3f("location");
        this.offset = section.getVector3f("offset");
        this.extra = section.getInt("extra", 0);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        Entity entity = event.getGameEntity().getEntity();
        if (particle == null || entity == null || !entity.isValid())
            return;

        Vector3f location = this.location.get(variablesPackage);
        Vector3f offset = this.offset.get(variablesPackage);

        entity.getWorld().spawnParticle(
                particle.get(variablesPackage),
                entity.getLocation().add(location.x, location.y, location.z),
                count.get(variablesPackage),
                offset.x, offset.y, offset.z,
                extra.get(variablesPackage)
        );
    }
}
