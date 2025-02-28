package fr.ninesliced.shotcave.game.chemistry.effect;

import fr.ninesliced.shotcave.api.IShotcave;
import fr.ninesliced.shotcave.api.chemistry.GameEffect;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;

public class BurnEffect extends GameEffect {
    public BurnEffect(IShotcave shotcave, ConfigurationSection config) {
        super(shotcave, config);
    }

    @Override
    public void onStart(IGameLivingEntity gameLivingEntity, int durationTicks) {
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

        double damageAmount = 1;
        if (gameLivingEntity.hasElement("tnt"))
            damageAmount = gameLivingEntity.getHealth();

        gameLivingEntity.damage(null, damageAmount, DamageReason.FIRE);
        GameUtil.spawnParticleAtBoundingBox(livingEntity, Particle.FLAME, 7);
    }

    @Override
    public String getLoreText(GameEffectParameters effectParameters) {
        double duration = GameUtil.ticksToSeconds(effectParameters.durationTicks());
        // Fire is applied at 1 HP/sec, so totalDamage == duration
        return Text.format("weapon.lore.effect.burn", duration, duration);
    }
}
