package fr.theobosse.shotcave.chemistry.effects;

import fr.theobosse.shotcave.api.IShotcave;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.chemistry.GameEffect;
import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.tool.GameUtil;
import fr.theobosse.shotcave.translation.Text;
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
    public void startEffect(IGameLivingEntity gameLivingEntity, int durationTicks) {
        this.assignEffectData(gameLivingEntity, durationTicks);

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
        GameUtil.spawnParticleAtBoundingBox(livingEntity, Particle.SPELL_MOB, 7);
    }

    @Override
    public String getLoreText(GameEffectParameters effectParameters) {
        double duration = GameUtil.ticksToSeconds(effectParameters.durationTicks());
        double totalDamage = duration * (damage / getIntervalSeconds());
        if (effectParameters.probability() <= 0.99)
            return Text.format("weapon.lore.effect.poison-prob", effectParameters.probability()*100, totalDamage, duration);
        else
            return Text.format("weapon.lore.effect.poison", totalDamage, duration);
    }

    public double getDamage() {
        return damage;
    }
}
