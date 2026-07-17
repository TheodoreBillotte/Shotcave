package fr.ninesliced.shotcave.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.animal.squid.Squid;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Creates client-side guardian and end-crystal beams using Minecraft 26.2 packets.
 * The fake entities are never added to the server world.
 */
public abstract class Laser {

    private static final Set<Laser> ACTIVE = ConcurrentHashMap.newKeySet();

    protected final int distanceSquared;
    protected final int duration;
    protected boolean durationInTicks;
    protected Location start;
    protected Location end;
    protected Plugin plugin;
    protected BukkitTask main;
    protected BukkitTask startMove;
    protected BukkitTask endMove;
    protected final Set<Player> show = ConcurrentHashMap.newKeySet();

    private final List<Runnable> executeEnd = new CopyOnWriteArrayList<>();

    protected Laser(Location start, Location end, int duration, int distance) {
        requireSameWorld(start, end);
        this.start = start.clone();
        this.end = end.clone();
        this.duration = duration;
        this.distanceSquared = distance < 0 ? -1 : distance * distance;
    }

    public Laser executeEnd(Runnable runnable) {
        executeEnd.add(runnable);
        return this;
    }

    public Laser durationInTicks() {
        durationInTicks = true;
        return this;
    }

    public void start(Plugin plugin) {
        if (main != null) {
            throw new IllegalStateException("Task already started");
        }
        this.plugin = plugin;
        ACTIVE.add(this);

        long period = durationInTicks ? 1L : 20L;
        main = new BukkitRunnable() {
            private int elapsed;

            @Override
            public void run() {
                if (duration >= 0 && elapsed >= duration) {
                    finish();
                    return;
                }
                updateViewers();
                elapsed++;
            }
        }.runTaskTimer(plugin, 0L, period);
    }

    public void stop() {
        if (main == null) {
            throw new IllegalStateException("Task not started");
        }
        finish();
    }

    /** Removes every active packet laser before a plugin reload or shutdown. */
    public static void stopAll() {
        for (Laser laser : List.copyOf(ACTIVE)) {
            laser.finish();
        }
    }

    private void finish() {
        BukkitTask task = main;
        main = null;
        if (task != null) {
            task.cancel();
        }
        cancelMove(startMove);
        cancelMove(endMove);

        for (Player player : List.copyOf(show)) {
            sendDestroyPackets(player);
        }
        show.clear();
        ACTIVE.remove(this);
        executeEnd.forEach(Runnable::run);
    }

    private static void cancelMove(BukkitTask task) {
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }

    private void updateViewers() {
        for (Player player : List.copyOf(show)) {
            if (!player.isOnline() || !isCloseEnough(player)) {
                show.remove(player);
                sendDestroyPackets(player);
            }
        }

        if (start.getWorld() == null) {
            return;
        }
        for (Player player : start.getWorld().getPlayers()) {
            if (isCloseEnough(player) && show.add(player)) {
                sendStartPackets(player, false);
            }
        }
    }

    public boolean isStarted() {
        return main != null;
    }

    public abstract LaserType getLaserType();

    public abstract void moveStart(Location location) throws ReflectiveOperationException;

    public abstract void moveEnd(Location location) throws ReflectiveOperationException;

    public Location getStart() {
        return start.clone();
    }

    public Location getEnd() {
        return end.clone();
    }

    public void moveStart(Location location, int ticks, Runnable callback) {
        startMove = moveInternal(location, ticks, startMove, this::getStart, this::moveStart, callback);
    }

    public void moveEnd(Location location, int ticks, Runnable callback) {
        endMove = moveInternal(location, ticks, endMove, this::getEnd, this::moveEnd, callback);
    }

    private BukkitTask moveInternal(Location destination, int ticks, BukkitTask previousTask,
                                    Supplier<Location> currentLocation,
                                    ReflectiveConsumer<Location> move,
                                    Runnable callback) {
        if (ticks <= 0) {
            throw new IllegalArgumentException("Ticks must be a positive value");
        }
        if (plugin == null) {
            throw new IllegalStateException("The laser must have been started at least once");
        }
        cancelMove(previousTask);

        Location initial = currentLocation.get();
        requireSameWorld(initial, destination);
        Vector step = destination.toVector().subtract(initial.toVector()).multiply(1.0D / ticks);

        return new BukkitRunnable() {
            private int elapsed;

            @Override
            public void run() {
                try {
                    move.accept(currentLocation.get().add(step));
                } catch (ReflectiveOperationException exception) {
                    plugin.getLogger().log(java.util.logging.Level.WARNING, "Unable to move packet laser", exception);
                    cancel();
                    return;
                }
                if (++elapsed >= ticks) {
                    cancel();
                    if (callback != null) {
                        callback.run();
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    protected abstract void sendStartPackets(Player player, boolean hasSeen);

    protected abstract void sendDestroyPackets(Player player);

    protected boolean isCloseEnough(Player player) {
        if (player.getWorld() != start.getWorld()) {
            return false;
        }
        if (distanceSquared == -1) {
            return true;
        }
        Location playerLocation = player.getLocation();
        Location endLocation = getEnd();
        return getStart().distanceSquared(playerLocation) <= distanceSquared
                || endLocation.getWorld() == player.getWorld()
                && endLocation.distanceSquared(playerLocation) <= distanceSquared;
    }

    private static void requireSameWorld(Location first, Location second) {
        if (first.getWorld() == null || first.getWorld() != second.getWorld()) {
            throw new IllegalArgumentException("Locations do not belong to the same world");
        }
    }

    private static ServerLevel level(Location location) {
        if (!(location.getWorld() instanceof CraftWorld world)) {
            throw new IllegalArgumentException("Location does not belong to a CraftBukkit world");
        }
        return world.getHandle();
    }

    private static ClientboundAddEntityPacket spawnPacket(net.minecraft.world.entity.Entity entity) {
        return new ClientboundAddEntityPacket(
                entity.getId(), entity.getUUID(), entity.getX(), entity.getY(), entity.getZ(),
                entity.getXRot(), entity.getYRot(), entity.getType(), 0,
                entity.getDeltaMovement(), entity.getYHeadRot()
        );
    }

    private static ClientboundSetEntityDataPacket metadataPacket(net.minecraft.world.entity.Entity entity) {
        List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> values =
                entity.getEntityData().getNonDefaultValues();
        return new ClientboundSetEntityDataPacket(entity.getId(), values == null ? List.of() : values);
    }

    private static ClientboundTeleportEntityPacket teleportPacket(net.minecraft.world.entity.Entity entity) {
        return ClientboundTeleportEntityPacket.teleport(
                entity.getId(), PositionMoveRotation.of(entity), Collections.emptySet(), entity.onGround()
        );
    }

    private static void send(Player player, Packet<?>... packets) {
        if (!player.isOnline()) {
            return;
        }
        CraftPlayer craftPlayer = (CraftPlayer) player;
        for (Packet<?> packet : packets) {
            craftPlayer.getHandle().connection.send(packet);
        }
    }

    public static class GuardianLaser extends Laser {

        private final Guardian guardian;
        private Squid squid;
        private LivingEntity endEntity;
        private Location correctStart;
        private Location correctEnd;

        public GuardianLaser(Location start, Location end, int duration, int distance)
                throws ReflectiveOperationException {
            super(start, end, duration, distance);
            guardian = createGuardian();
            squid = createSquid();
            guardian.setActiveAttackTarget(squid.getId());
        }

        public GuardianLaser(Location start, LivingEntity endEntity, int duration, int distance)
                throws ReflectiveOperationException {
            super(start, endEntity.getLocation(), duration, distance);
            guardian = createGuardian();
            this.endEntity = endEntity;
            guardian.setActiveAttackTarget(endEntity.getEntityId());
        }

        private Guardian createGuardian() {
            Guardian entity = new Guardian(EntityTypes.GUARDIAN, level(start));
            prepare(entity, getCorrectStart());
            return entity;
        }

        private Squid createSquid() {
            Squid entity = new Squid(EntityTypes.SQUID, level(end));
            prepare(entity, getCorrectEnd());
            return entity;
        }

        private static void prepare(net.minecraft.world.entity.Entity entity, Location location) {
            entity.setInvisible(true);
            entity.setSilent(true);
            entity.setNoGravity(true);
            entity.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        }

        @Override
        public LaserType getLaserType() {
            return LaserType.GUARDIAN;
        }

        public void attachEndEntity(LivingEntity entity) throws ReflectiveOperationException {
            if (entity.getWorld() != start.getWorld()) {
                throw new IllegalArgumentException("Attached entity is not in the same world as the laser");
            }
            endEntity = entity;
            guardian.setActiveAttackTarget(entity.getEntityId());
            for (Player player : show) {
                send(player, metadataPacket(guardian));
            }
        }

        public Entity getEndEntity() {
            return endEntity;
        }

        @Override
        public Location getEnd() {
            return endEntity == null ? super.getEnd() : endEntity.getLocation();
        }

        private Location getCorrectStart() {
            if (correctStart == null) {
                correctStart = start.clone().subtract(0, 0.5, 0);
            }
            return correctStart.clone();
        }

        private Location getCorrectEnd() {
            if (correctEnd == null) {
                correctEnd = end.clone().subtract(0, 0.5, 0);
                Vector corrective = correctEnd.toVector().subtract(getCorrectStart().toVector());
                if (corrective.lengthSquared() > 0) {
                    correctEnd.subtract(corrective.normalize());
                }
            }
            return correctEnd.clone();
        }

        @Override
        protected boolean isCloseEnough(Player player) {
            return player == endEntity || super.isCloseEnough(player);
        }

        @Override
        protected void sendStartPackets(Player player, boolean hasSeen) {
            if (squid == null) {
                send(player, spawnPacket(guardian), metadataPacket(guardian));
            } else {
                send(player, spawnPacket(guardian), spawnPacket(squid),
                        metadataPacket(guardian), metadataPacket(squid));
            }
        }

        @Override
        protected void sendDestroyPackets(Player player) {
            if (squid == null) {
                send(player, new ClientboundRemoveEntitiesPacket(guardian.getId()));
            } else {
                send(player, new ClientboundRemoveEntitiesPacket(guardian.getId(), squid.getId()));
            }
        }

        @Override
        public void moveStart(Location location) throws ReflectiveOperationException {
            requireSameWorld(location, end);
            start = location.clone();
            correctStart = null;
            correctEnd = null;
            prepare(guardian, getCorrectStart());
            for (Player player : show) {
                send(player, teleportPacket(guardian));
            }
            if (squid != null) {
                prepare(squid, getCorrectEnd());
                for (Player player : show) {
                    send(player, teleportPacket(squid));
                }
            }
        }

        @Override
        public void moveEnd(Location location) throws ReflectiveOperationException {
            requireSameWorld(start, location);
            end = location.clone();
            correctEnd = null;

            if (squid == null) {
                squid = createSquid();
                for (Player player : show) {
                    send(player, spawnPacket(squid), metadataPacket(squid));
                }
            } else {
                prepare(squid, getCorrectEnd());
                for (Player player : show) {
                    send(player, teleportPacket(squid));
                }
            }

            if (endEntity != null) {
                endEntity = null;
                guardian.setActiveAttackTarget(squid.getId());
                for (Player player : show) {
                    send(player, metadataPacket(guardian));
                }
            }
        }

        public void callColorChange() throws ReflectiveOperationException {
            for (Player player : show) {
                send(player, metadataPacket(guardian));
            }
        }
    }

    public static class CrystalLaser extends Laser {

        private final EndCrystal crystal;

        public CrystalLaser(Location start, Location end, int duration, int distance)
                throws ReflectiveOperationException {
            super(start, end, duration, distance);
            crystal = new EndCrystal(EntityTypes.END_CRYSTAL, level(start));
            crystal.setInvisible(true);
            crystal.setShowBottom(false);
            crystal.setBeamTarget(blockPosition(end));
            crystal.snapTo(start.getX(), start.getY(), start.getZ(), start.getYaw(), start.getPitch());
        }

        private static BlockPos blockPosition(Location location) {
            return new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        }

        @Override
        public LaserType getLaserType() {
            return LaserType.ENDER_CRYSTAL;
        }

        @Override
        protected void sendStartPackets(Player player, boolean hasSeen) {
            send(player, spawnPacket(crystal), metadataPacket(crystal));
        }

        @Override
        protected void sendDestroyPackets(Player player) {
            send(player, new ClientboundRemoveEntitiesPacket(crystal.getId()));
        }

        @Override
        public void moveStart(Location location) throws ReflectiveOperationException {
            requireSameWorld(location, end);
            start = location.clone();
            crystal.snapTo(start.getX(), start.getY(), start.getZ(), start.getYaw(), start.getPitch());
            for (Player player : show) {
                send(player, teleportPacket(crystal));
            }
        }

        @Override
        public void moveEnd(Location location) throws ReflectiveOperationException {
            requireSameWorld(start, location);
            end = location.clone();
            crystal.setBeamTarget(blockPosition(end));
            for (Player player : show) {
                send(player, metadataPacket(crystal));
            }
        }
    }

    public enum LaserType {
        GUARDIAN,
        ENDER_CRYSTAL;

        public Laser create(Location start, Location end, int duration, int distance)
                throws ReflectiveOperationException {
            return switch (this) {
                case GUARDIAN -> new GuardianLaser(start, end, duration, distance);
                case ENDER_CRYSTAL -> new CrystalLaser(start, end, duration, distance);
            };
        }
    }

    @FunctionalInterface
    public interface ReflectiveConsumer<T> {
        void accept(T value) throws ReflectiveOperationException;
    }
}
