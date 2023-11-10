package fr.theobosse.shotcave.objects;

import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.chemistry.GameEffect;
import fr.theobosse.shotcave.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.game.GamePlayer;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.tools.GameMath;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Predicate;

public class Explosion {
    @NotNull private final Location explosionLoc;
    @Nullable private final Entity sourceEntity;
    private final double range;
    private final double damage;
    private final Predicate<Entity> filter;
    private final ArrayList<GameEffectParameters> effects;

    public Explosion(Location explosionLoc, double range, double damage, Predicate<Entity> filter) {
        this(explosionLoc, null, range, damage, filter);
    }

    public Explosion(Location explosionLoc, double range, double damage, boolean playerFriendly) {
        this(explosionLoc, null, range, damage, playerFriendly ? (e) -> (!(e instanceof Player)) : (e) -> true);
    }

    public Explosion(Entity entity, double range, double damage, boolean playerFriendly) {
        this(entity, range, damage, playerFriendly, new ArrayList<>());
    }

    public Explosion(Entity entity, double range, double damage, boolean playerFriendly, ArrayList<GameEffectParameters> effects) {
        this(entity.getLocation(), null, range, damage,
                playerFriendly ?
                (e) -> !(e instanceof Player || e == entity || e.isDead()) :
                (e) -> !(e == entity || e.isDead()),
        effects);
    }

    public Explosion(@NotNull Location explosionLoc, @Nullable Entity sourceEntity, double range, double damage, Predicate<Entity> filter) {
        this(explosionLoc, sourceEntity, range, damage, filter, new ArrayList<>());
    }

    public Explosion(@NotNull Location explosionLoc, @Nullable Entity sourceEntity, double range, double damage,
                     Predicate<Entity> filter, ArrayList<GameEffectParameters> effects) {
        this.explosionLoc = explosionLoc;
        this.sourceEntity = sourceEntity;
        this.range = range;
        this.damage = damage;
        this.filter = filter;
        this.effects = effects;
    }

    public void spawn() {
        World world = explosionLoc.getWorld();
        assert world != null;
        world.spawnParticle(Particle.EXPLOSION_HUGE, explosionLoc, 1);
        world.playSound(explosionLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

        for (Entity ent : explosionLoc.getWorld().getNearbyEntities(explosionLoc, range, range, range)) {
            if (filter.test(ent) && !GamePlayer.isPlayerGhost(ent)) {
                double dmg = getRangeDamage(explosionLoc, ent.getLocation(), range, damage);
                IGameLivingEntity livingEnt = EntityManager.getGameLivingEntity(ent);

                if (livingEnt != null) {
                    livingEnt.damage(sourceEntity, dmg, DamageReason.EXPLOSION);
                    for (GameEffectParameters effectParam: this.effects) {
                        livingEnt.applyEffect(effectParam.effect(), effectParam.durationTicks());
                    }
                }
//                else if (ent instanceof Player victim) {
//                    victim.damage(dmg, sourceEntity);
//                }
            }
        }

        int r = (int) Math.round(range);
        for (int ix = -r; ix <= r; ix++) {
            for (int iy = -r; iy <= r; iy++) {
                for (int iz = -r; iz <= r; iz++) {
                    if ((ix*ix + iy*iy + iz*iz) <= range * range) {
                        Block block = explosionLoc.clone().add(ix, iy, iz).getBlock();
                        LootCrate lootCrate = LootCrate.getLootCrate(block);
                        if (lootCrate != null)
                            lootCrate.open(block, null);
                    }
                }
            }
        }
    }


    /**
     * Returns the damage an entity should take when hit by the explosion. Full damage is applied if victim is within
     * half the range; otherwise it linearly decreases.
     *
     * @param source The explosion source's location
     * @param victim The victim's location
     * @return The damage that should be applied to the victim
     */
    private static double getRangeDamage(Location source, Location victim, double range, double damage) {
        double distFac = 1 - (source.distance(victim) / range);
        distFac = GameMath.clamp(distFac * 2, 0.0, 1.0);
        return damage * distFac;
    }
}