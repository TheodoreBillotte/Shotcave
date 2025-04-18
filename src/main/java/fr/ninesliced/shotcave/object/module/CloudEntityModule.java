package fr.ninesliced.shotcave.object.module;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.api.object.module.IUpdateModule;
import fr.ninesliced.shotcave.tool.ConfigUtils;
import fr.ninesliced.shotcave.tool.EntityUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.ContextVariables;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

public class CloudEntityModule extends GameAction implements IUpdateModule {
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
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        ContextVariables variables = object.getContextVariables();

        variables.setInt("spawn-delay", this.cloudMaxSpawnDelay);
        variables.setString("cloud-uuid", "[null]");
        variables.setBoolean("is-spawned", false);
    }

    @Override
    public void onUpdate(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        ContextVariables variables = object.getContextVariables();

        if (!(object instanceof IGameEntity gameEntity))
            return;

        Entity entity = gameEntity.getEntity();

        if (!(entity instanceof BlockDisplay display))
            return;

        if (!variables.getValue("is-spawned").getBoolean()) {
            int spawnDelay = variables.getValue("spawn-delay").getInt();
            if (spawnDelay > 0)
                variables.setInt("spawn-delay", spawnDelay - 1);
            entity.getWorld().spawnParticle(Particle.CRIT, entity.getLocation(), 30);

            if (variables.getValue("spawn-delay").getInt() <= 0) {
                AreaEffectCloud cloud = spawnAreaEffectCloud(display);
                variables.setBoolean("is-spawned", true);
                variables.setString("cloud-uuid", cloud.getUniqueId().toString());
            }
        }

        if (!variables.getValue("cloud-uuid").getString().equals("[null]")) {
            Entity cloudEnt = EntityUtil.getEntityFromVariables(variables, "cloud-uuid");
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
