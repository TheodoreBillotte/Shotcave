package fr.theobosse.roguelike.objects.enemies.effectcloud;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.RunnableEnemy;
import fr.theobosse.roguelike.tools.ConfigUtils;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.EntityUtil;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.UUID;

public class CustomEffectCloud extends RunnableEnemy {
    private final double cloudRadiusOnUse;
    private final double radiusPerTick;
    private Color cloudColor;
    private final int cloudMaxSpawnDelay;
    private final int cloudDuration;
    private final double cloudRadius;
    private final int cloudDurationOnUse;
//    private final Particle cloudParticle;
    private final boolean cloudIsSingleUse;
    private final PotionEffect potionEffect;

    public CustomEffectCloud(ConfigurationSection config) {
        super(config);
        this.potionEffect = ConfigUtils.getPotionEffect(config.getConfigurationSection("effect"));
        this.cloudMaxSpawnDelay = config.getInt("cloud.spawn-delay", 20);
//        if (config.contains("cloud.particle"))
//            this.cloudParticle = Particle.valueOf(config.getString("cloud.particle", "SPELL"));
//        else
//            this.cloudParticle = null;
        this.cloudColor = ConfigUtils.getColor(config.getConfigurationSection("cloud.color"));
        this.cloudDuration = config.getInt("cloud.duration", 200);
        this.cloudRadius = config.getDouble("cloud.radius", 3);
        this.cloudDurationOnUse = config.getInt("cloud.duration-on-use", 20*5);
        this.cloudIsSingleUse = config.getBoolean("cloud.is-single-use", false);
        this.cloudRadiusOnUse = config.getDouble("cloud.radius-on-use", 0.5);
        this.radiusPerTick = config.getDouble("cloud.radius-per-tick", 0);
    }

    public Entity spawn(Location loc, Game game, boolean isBoss, LivingEntity summoner, boolean isImportant) {
        Entity entity = super.spawn(loc, game, isBoss, summoner, isImportant);

        DataManager dataManager = new DataManager(entity);
        dataManager.setInt("spawn-delay", this.cloudMaxSpawnDelay);
        dataManager.setString("cloud-uuid", "[null]");
        dataManager.setBoolean("is-spawned", false);

        return entity;
    }

    @Override
    public void run(int deltaTimeTicks, Game game, Entity entity) {
        DataManager dataManager = new DataManager(entity);

        if (!(entity instanceof BlockDisplay display))
            return;

        if (!dataManager.getBoolean("is-spawned")) {
            dataManager.sub("spawn-delay", deltaTimeTicks);
            entity.getWorld().spawnParticle(Particle.CRIT, entity.getLocation(), 30);

            if (dataManager.getInt("spawn-delay") < 0) {
                AreaEffectCloud cloud = spawnAreaEffectCloud(display);
                dataManager.setBoolean("is-spawned", true);
                dataManager.setString("cloud-uuid", cloud.getUniqueId().toString());
            }
        }

        if (dataManager.getString("cloud-uuid") != "[null]") {
            Entity cloudEnt = EntityUtil.getEntityFromDataManager(dataManager, "cloud-uuid");
            if (cloudEnt == null || cloudEnt.isDead())
                this.die(entity);
        }
    }

    @NotNull
    protected AreaEffectCloud spawnAreaEffectCloud(BlockDisplay display) {
        AreaEffectCloud cloud = display.getWorld().spawn(display.getLocation(), AreaEffectCloud.class, (cld) -> {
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
        return cloud;
    }
}
