package fr.theobosse.shotcave.chemistry.effects;

import fr.theobosse.shotcave.api.IShotcave;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PetroleumSoakEffect extends GameEffect {
    public PetroleumSoakEffect(IShotcave shotcave, ConfigurationSection config) {
        super(shotcave, config);
    }

    @Override
    public void startEffect(IGameLivingEntity gameLivingEntity, int durationTicks) {
        this.assignEffectData(gameLivingEntity, durationTicks);

        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();
        livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, durationTicks, 1, false, false));
    }

    @Override
    public void onEffectEnd(IGameLivingEntity gameLivingEntity) {

    }

    @Override
    public void update(IGameLivingEntity gameLivingEntity) {
        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();
        GameUtil.spawnParticleAtBoundingBox(livingEntity,  Particle.SQUID_INK, 7);
    }

    @Override
    public String getLoreText(GameEffectParameters effectParameters) {
        return Text.format("weapon.lore.effect.petroleum-soak", GameUtil.ticksToSeconds(effectParameters.durationTicks()));
    }
}
