package fr.theobosse.shotcave.chemistry.effects;

import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.chemistry.GameEffect;
import fr.theobosse.shotcave.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.translation.Text;
import fr.theobosse.shotcave.ui.DisplayText;
import org.bukkit.Location;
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

public class BurnEffect extends GameEffect {
    public BurnEffect(ConfigurationSection config) {
        super(config);
    }

    @Override
    public void startEffect(IGameLivingEntity gameLivingEntity, int durationTicks) {
        this.assignEffectData(gameLivingEntity, durationTicks);

        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();
        livingEntity.setVisualFire(true);
    }

    @Override
    public void onEffectEnd(IGameLivingEntity gameLivingEntity) {
        gameLivingEntity.getLivingEntity().setVisualFire(false);
    }

    @Override
    public void update(IGameLivingEntity gameLivingEntity) {
        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();

        gameLivingEntity.damage(null, 1, DamageReason.FIRE, null, false);
        GameUtil.spawnParticleAtBoundingBox(livingEntity, Particle.FLAME, 7);
    }

    @Override
    public String getLoreText(GameEffectParameters effectParameters) {
        double duration = GameUtil.ticksToSeconds(effectParameters.durationTicks());
        // Fire is applied at 1 HP/sec, so totalDamage == duration
        return Text.format("weapon.lore.effect.burn", duration, duration);
    }
}
