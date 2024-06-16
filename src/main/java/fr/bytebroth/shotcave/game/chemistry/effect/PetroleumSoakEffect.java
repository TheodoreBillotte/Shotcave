package fr.bytebroth.shotcave.game.chemistry.effect;

import fr.bytebroth.shotcave.api.IShotcave;
import fr.bytebroth.shotcave.api.chemistry.GameEffect;
import fr.bytebroth.shotcave.api.chemistry.GameEffectParameters;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.translation.Text;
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
    public void onStart(IGameLivingEntity gameLivingEntity, int durationTicks) {
        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();
        livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, durationTicks, 1, false, false));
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
