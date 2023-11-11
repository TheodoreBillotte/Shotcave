package fr.theobosse.shotcave.chemistry.effects;

import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.chemistry.GameEffect;
import fr.theobosse.shotcave.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.tools.GameUtil;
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

public class PoisonEffect extends GameEffect {
    private final double damage;
    public PoisonEffect(ConfigurationSection config) {
        super(config);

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
        return Text.format("weapon.lore.effect.poison", totalDamage, duration);
    }

    public double getDamage() {
        return damage;
    }
}
