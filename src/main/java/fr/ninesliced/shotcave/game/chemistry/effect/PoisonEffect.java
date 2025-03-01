package fr.ninesliced.shotcave.game.chemistry.effect;

import fr.ninesliced.shotcave.api.IShotcave;
import fr.ninesliced.shotcave.api.chemistry.GameEffect;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.translation.Text;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;

public class PoisonEffect extends GameEffect {
    private final double damage;
    public PoisonEffect(IShotcave shotcave, ConfigurationSection config) {
        super(shotcave, config);

        this.damage = config.getDouble("damage", 1);
    }

    @Override
    public void onStart(IGameLivingEntity gameLivingEntity, int durationTicks) {
        long startTime = System.currentTimeMillis();
        long durationMillis = GameUtil.ticksToMillis(durationTicks);

        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();
    }

    @Override
    public void onEffectEnd(IGameLivingEntity gameLivingEntity) {

    }

    @Override
    public void update(IGameLivingEntity gameLivingEntity) {
        gameLivingEntity.damage(null, getDamage(), DamageReason.POISON);

        LivingEntity livingEntity = gameLivingEntity.getLivingEntity();
        GameUtil.spawnColoredParticleAtBoundingBox(livingEntity, Particle.ENTITY_EFFECT, Color.LIME);
    }

    @Override
    public String getLoreText(GameEffectParameters effectParameters) {
        double duration = GameUtil.ticksToSeconds(effectParameters.durationTicks());
        double totalDamage = duration * (damage / getIntervalSeconds());
        return Text.format("weapon.lore.effect.poison", totalDamage, duration);
    }

    public double getDamage() {
        return damage;
    }
}
