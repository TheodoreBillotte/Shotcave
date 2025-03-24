package fr.ninesliced.shotcave.object.entity.module;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityUpdateModule;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.EntityUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

public class CloudEntityModule extends GameEntityUpdateModule {
    private PotionEffect potionEffect;
    private int cloudMaxSpawnDelay;
    private Color cloudColor;
    private int cloudDuration;
    private double cloudRadius;
    private int cloudDurationOnUse;
    private boolean cloudIsSingleUse;
    private double cloudRadiusOnUse;
    private double radiusPerTick;

    public CloudEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.potionEffect = ConfigUtils.getPotionEffect(section.getConfigurationSection("effect"));
        this.cloudMaxSpawnDelay = section.getInt("spawn-delay", 20);
        this.cloudColor = ConfigUtils.getColor(section.getConfigurationSection("color"));
        this.cloudDuration = section.getInt("duration", 200);
        this.cloudRadius = section.getDouble("radius", 3);
        this.cloudDurationOnUse = section.getInt("duration-on-use", 20 * 5);
        this.cloudIsSingleUse = section.getBoolean("is-single-use", false);
        this.cloudRadiusOnUse = section.getDouble("radius-on-use", 0.5);
        this.radiusPerTick = section.getDouble("radius-per-tick", 0);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        IDataContainer dataManager = event.getGameEntity().getDataContainer();

        dataManager.setInt("spawn-delay", this.cloudMaxSpawnDelay);
        dataManager.setString("cloud-uuid", "[null]");
        dataManager.setBoolean("is-spawned", false);
    }

    @Override
    public void onUpdate(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameEntity gameEntity = event.getGameEntity();
        IDataContainer dataManager = gameEntity.getDataContainer();
        Entity entity = gameEntity.getEntity();

        if (!(entity instanceof BlockDisplay display))
            return;

        if (!dataManager.getBoolean("is-spawned")) {
            dataManager.sub("spawn-delay", 1);
            entity.getWorld().spawnParticle(Particle.CRIT, entity.getLocation(), 30);

            if (dataManager.getInt("spawn-delay") <= 0) {
                AreaEffectCloud cloud = spawnAreaEffectCloud(display);
                dataManager.setBoolean("is-spawned", true);
                dataManager.setString("cloud-uuid", cloud.getUniqueId().toString());
            }
        }

        if (!dataManager.getString("cloud-uuid").equals("[null]")) {
            Entity cloudEnt = EntityUtil.getEntityFromDataManager(dataManager, "cloud-uuid");
            if (cloudEnt == null || cloudEnt.isDead())
                entity.remove();
        }
    }

    @NotNull
    protected AreaEffectCloud spawnAreaEffectCloud(BlockDisplay display) {
        return display.getWorld().spawn(display.getLocation(), AreaEffectCloud.class, (cld) -> {
            cld.setWaitTime(0);
            cld.addCustomEffect(this.potionEffect, false);
            cld.setRadius((float) this.cloudRadius);
            cld.setDuration(this.cloudDuration);
            if (this.cloudIsSingleUse)
                cld.setDurationOnUse(this.cloudDuration + 200);
            else
                cld.setDurationOnUse(this.cloudDurationOnUse);

            cld.setRadiusPerTick((float) this.radiusPerTick);
            cld.setRadiusOnUse((float) this.cloudRadiusOnUse);

            cld.setColor(this.cloudColor);
        });
    }
}
