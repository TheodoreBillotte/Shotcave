package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.IGameEntity;
import fr.theobosse.shotcave.api.entities.modules.GameEntityUpdateModule;
import fr.theobosse.shotcave.tools.ConfigUtils;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.joml.Vector3f;

public class ParticleEntityModule extends GameEntityUpdateModule {
    private final Particle particle;
    private final Vector3f location;
    private final Vector3f offset;
    private final int extra;
    private final int count;

    public ParticleEntityModule(ConfigurationSection section) {
        super(section);

        Particle particleValue;
        try {
            particleValue = Particle.valueOf(section.getString("type"));
        } catch (IllegalArgumentException e) {
            particleValue = null;
            LoggerUtil.warning("Invalid particle type: " + section.getString("type"));
        }

        this.particle = particleValue;
        this.count = section.getInt("count", 5);
        this.location = ConfigUtils.getVector3f(section.getConfigurationSection("location"));
        this.offset = ConfigUtils.getVector3f(section.getConfigurationSection("offset"));
        this.extra = section.getInt("extra", 0);
    }

    @Override
    public void onUpdate(IGameEntity gameEntity) {
        Entity entity = gameEntity.getEntity();
        if (particle == null || entity == null || !entity.isValid() || entity.getTicksLived() % 5 != 0)
            return;

        entity.getWorld().spawnParticle(
                particle,
                entity.getLocation().add(location.x, location.y, location.z),
                count,
                offset.x, offset.y, offset.z,
                extra
        );
    }
}
