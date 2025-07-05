package fr.ninesliced.shotcave.object;

import fr.ninesliced.shotcave.api.event.chemistry.GameEffectParameter;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.event.lootcrate.GameLootCrateDamagedEvent;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.chemistry.IGameEffectObject;
import fr.ninesliced.shotcave.api.object.entity.IGameAlly;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.tool.GameMath;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class Explosion {
    private final IGame game;
    @NotNull private final Location explosionLoc;
    @Nullable private final IGameEntity sourceEntity;
    private final double range;
    private final double damage;
    private final List<GameEffectParameter> effects;
    private final boolean playerFriendly;

    public Explosion(IGame game, Location explosionLoc, double range, double damage, boolean playerFriendly) {
        this(game, explosionLoc, null, range, damage, playerFriendly);
    }

    public Explosion(IGame game, IGameEntity entity, double range, double damage, boolean playerFriendly) {
        this(game, entity, range, damage, playerFriendly, new ArrayList<>());
    }

    public Explosion(IGame game, IGameEntity entity, double range, double damage, boolean playerFriendly, List<GameEffectParameter> effects) {
        this(game, entity.getEntity().getLocation(), entity, range, damage, playerFriendly, effects);
    }

    public Explosion(IGame game, @NotNull Location explosionLoc, @Nullable IGameEntity sourceEntity, double range, double damage, boolean playerFriendly) {
        this(game, explosionLoc, sourceEntity, range, damage, playerFriendly, new ArrayList<>());
    }

    public Explosion(IGame game, @NotNull Location explosionLoc, @Nullable IGameEntity sourceEntity, double range, double damage,
                     boolean playerFriendly, List<GameEffectParameter> effects) {
        this.game = game;
        this.explosionLoc = explosionLoc;
        this.sourceEntity = sourceEntity;
        this.range = range;
        this.damage = damage;
        this.playerFriendly = playerFriendly;
        this.effects = effects;
    }

    public void spawn() {
        World world = explosionLoc.getWorld();
        assert world != null;
        world.spawnParticle(Particle.EXPLOSION, explosionLoc, (int) damage);
        world.playSound(explosionLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

        for (Entity ent : explosionLoc.getWorld().getNearbyEntities(explosionLoc, range, range, range)) {
            IGameLivingEntity livingEnt = GameManager.getInstance().getGameLivingEntity(ent);
            if (canDamage(livingEnt)) {
                double dmg = getRangeDamage(explosionLoc, ent.getLocation(), range, damage);
                livingEnt.damage(sourceEntity, dmg, DamageReason.EXPLOSION);
                for (GameEffectParameter effectParam: this.effects) {
                    livingEnt.applyEffect(effectParam.effect(), sourceEntity, effectParam.duration());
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
                            lootCrate.open(sourceEntity, damage, GameLootCrateDamagedEvent.Cause.EXPLODE, null);
                    }
                }
            }
        }
    }

    private boolean canDamage(IGameLivingEntity livingEnt) {
        return livingEnt != null && livingEnt != sourceEntity && (!(livingEnt instanceof IGameAlly) || !isPlayerFriendly());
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

    public List<GameEffectParameter> getEffects() {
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

    public boolean isPlayerFriendly() {
        return playerFriendly;
    }
}