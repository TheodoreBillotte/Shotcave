package fr.bytebroth.shotcave.game.chemistry.effect;

import fr.bytebroth.shotcave.api.IShotcave;
import fr.bytebroth.shotcave.api.chemistry.GameEffect;
import fr.bytebroth.shotcave.api.chemistry.GameEffectParameters;
import fr.bytebroth.shotcave.api.event.enums.DamageReason;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.translation.Text;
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
        GameUtil.spawnParticleAtBoundingBox(livingEntity, Particle.ENTITY_EFFECT, 7);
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
