package fr.theobosse.shotcave.object;

import fr.theobosse.shotcave.api.event.enums.DamageReason;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.object.entity.IGameEntity;
import fr.theobosse.shotcave.api.object.entity.IGameLivingEntity;
import fr.theobosse.shotcave.api.chemistry.GameEffectParameters;
import fr.theobosse.shotcave.api.object.lootcrate.ILootCrate;
import fr.theobosse.shotcave.game.GamePlayer;
import fr.theobosse.shotcave.manager.ShotcaveGameManager;
import fr.theobosse.shotcave.object.lootcrate.LootCrateManager;
import fr.theobosse.shotcave.tool.GameMath;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class Explosion {
    private final IGame game;
    @NotNull private final Location explosionLoc;
    @Nullable private final IGameEntity sourceEntity;
    private final double range;
    private final double damage;
    private final Predicate<Entity> filter;
    private final List<GameEffectParameters> effects;

    public Explosion(IGame game, Location explosionLoc, double range, double damage, Predicate<Entity> filter) {
        this(game, explosionLoc, null, range, damage, filter);
    }

    public Explosion(IGame game, Location explosionLoc, double range, double damage, boolean playerFriendly) {
        this(game, explosionLoc, null, range, damage, playerFriendly ? (e) -> (!(e instanceof Player)) : (e) -> true);
    }

    public Explosion(IGame game, IGameEntity entity, double range, double damage, boolean playerFriendly) {
        this(game, entity, range, damage, playerFriendly, new ArrayList<>());
    }

    public Explosion(IGame game, IGameEntity entity, double range, double damage, boolean playerFriendly, ArrayList<GameEffectParameters> effects) {
        this(game, entity.getEntity().getLocation(), entity, range, damage,
                playerFriendly ?
                (e) -> !(e instanceof Player || e == entity || e.isDead()) :
                (e) -> !(e == entity || e.isDead()),
        effects);
    }

    public Explosion(IGame game, @NotNull Location explosionLoc, @Nullable IGameEntity sourceEntity, double range, double damage, Predicate<Entity> filter) {
        this(game, explosionLoc, sourceEntity, range, damage, filter, new ArrayList<>());
    }

    public Explosion(IGame game, @NotNull Location explosionLoc, @Nullable IGameEntity sourceEntity, double range, double damage,
                     Predicate<Entity> filter, ArrayList<GameEffectParameters> effects) {
        this.game = game;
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
                IGameLivingEntity livingEnt = ShotcaveGameManager.getGameLivingEntityStatic(ent);

                if (livingEnt != null) {
                    livingEnt.damage(sourceEntity, dmg, DamageReason.EXPLOSION);
                    for (GameEffectParameters effectParam: this.effects) {
                        livingEnt.applyEffect(effectParam.effect(), effectParam.durationTicks());
                    }
                }
            }
        }

        if (sourceEntity == null)
            return;

        int r = (int) Math.round(range);
        for (int ix = -r; ix <= r; ix++) {
            for (int iy = -r; iy <= r; iy++) {
                for (int iz = -r; iz <= r; iz++) {
                    if ((ix*ix + iy*iy + iz*iz) <= range * range) {
                        Block block = explosionLoc.clone().add(ix, iy, iz).getBlock();
                        ILootCrate lootCrate = this.game.getLootCrate(block);
                        if (lootCrate != null)
                            lootCrate.open(sourceEntity);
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
        GameMath math = new GameMath();

        double distFac = 1 - (source.distance(victim) / range);
        distFac = math.clamp(distFac * 2, 0.0, 1.0);
        return damage * distFac;
    }

    public ArrayList<GameEffectParameters> getEffects() {
        return effects;
    }

    public double getRange() {
        return range;
    }

    public double getDamage() {
        return damage;
    }

    public IGame getGame() {
        return game;
    }

    public @Nullable IGameEntity getSourceEntity() {
        return sourceEntity;
    }

    public @NotNull Location getExplosionLoc() {
        return explosionLoc;
    }

    public Predicate<Entity> getFilter() {
        return filter;
    }
}