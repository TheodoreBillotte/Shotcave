package fr.theobosse.shotcave.chemistry.effects;

import fr.theobosse.shotcave.api.IShotcave;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Transformation;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class FrostEffect extends GameEffect {
    private final double damage;
    private final int slownessAmplifier;
    private final Material block;
    private final double FIRE_DAMAGE_MULTIPLIER = 2;
    public FrostEffect(IShotcave shotcave, ConfigurationSection config) {
        super(shotcave, config);

        this.damage = config.getDouble("damage", 1);
        this.slownessAmplifier = config.getInt("slowness", 2);
        this.block = Material.valueOf(config.getString("block", "ICE").toUpperCase());
    }

    @Override
    public void startEffect(IGameLivingEntity gameLivingEntity, int durationTicks) {
        this.assignEffectData(gameLivingEntity, durationTicks);

        long startTime = System.currentTimeMillis();
        long durationMillis = GameUtil.ticksToMillis(durationTicks);

        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();

        livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, durationTicks, slownessAmplifier, false, false));

        float width = (float) livingEntity.getWidth() + 0.1f;
        DisplayText.spawnFollowingBlockDisplay(
                gameLivingEntity.getLivingEntity(),
                new Vector3d(0, livingEntity.getHeight()-width/2, 0),
                Material.ICE,
                (entity -> {
                    if (!(entity instanceof BlockDisplay display))
                        return;
                    display.setTransformation(new Transformation(
                            new Vector3f(-width/2, -width/2, -width/2),
                            display.getTransformation().getLeftRotation(),
                            new Vector3f(width, width, width),
                            display.getTransformation().getRightRotation()
                    ));
                    if (System.currentTimeMillis() > startTime + durationMillis) {
                        entity.remove();
                    }
                })
        );
    }

    @Override
    public void onEffectEnd(IGameLivingEntity gameLivingEntity) {

    }

    @Override
    public void update(IGameLivingEntity gameLivingEntity) {
        boolean hasFire = gameLivingEntity.hasElement("fire");
        gameLivingEntity.damage(
                null,
                getDamage() * (hasFire ? FIRE_DAMAGE_MULTIPLIER : 1),
                DamageReason.FROST,
                hasFire
        );

        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();
        GameUtil.spawnParticleAtBoundingBox(livingEntity, Particle.SNOWFLAKE, 7);
    }

    @Override
    public String getLoreText(GameEffectParameters effectParameters) {
        double duration = GameUtil.ticksToSeconds(effectParameters.durationTicks());
        double totalDamage = duration * (damage / getIntervalSeconds());
        return Text.format("weapon.lore.effect.frost", totalDamage, duration);
    }

    public double getDamage() {
        return damage;
    }
}
