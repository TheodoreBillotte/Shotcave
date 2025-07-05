package fr.ninesliced.shotcave.ui;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitRunnable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class FloatingDisplay {

    public static ArmorStand spawnFloatingText(Location loc, String text) {
        return spawnFloatingText(loc, text, 0.0);
    }

    public static ArmorStand spawnFloatingText(Location loc, String text, double randomAmount) {
        return spawnFloatingText(loc, text, randomAmount, -1);
    }

    public static ArmorStand spawnFloatingText(Location loc, String text, double randomAmount, int delayTicks) {
        if (loc.getWorld() == null)
            return null;
        Random rnd = new Random();
        ArmorStand armorStand = loc.getWorld().spawn(
                loc.clone().add(
                    randomAmount * (rnd.nextDouble() * 2 - 1),
                    randomAmount * (rnd.nextDouble() * 2 - 1) + 2,
                    randomAmount * (rnd.nextDouble() * 2 - 1)
                ),
                ArmorStand.class,
                (as) -> {
                    as.setVisible(false);
                    as.setCustomName(text);
                    if (!(text == null || text.isEmpty())) as.setCustomNameVisible(true);
                    as.setGravity(false);
                    as.setMarker(true);
                }
        );
        if (delayTicks > 0)
            Bukkit.getScheduler().runTaskLater(Shotcave.instance, armorStand::remove, delayTicks);

        return armorStand;
    }

    public static ArmorStand spawnFollowingText(IGameEntity followed, Vector3d offset, String text, Consumer<Entity> updateFunc) {
        ArmorStand as = spawnFloatingText(followed.getEntity().getLocation(), text, 0.0);
        if (as == null)
            return null;
        new FollowRunnable(as, followed, offset, updateFunc);
        return as;
    }

    public static ArmorStand spawnFollowingText(IGameEntity followed, Vector3d offset, String text) {
        return spawnFollowingText(followed, offset, text, as -> {
        });
    }

    public static BlockDisplay spawnFloatingBlockDisplay(Location loc, BlockData blockData, int delay) {
        if (loc.getWorld() == null)
            return null;
        BlockDisplay blockDisplay = loc.getWorld().spawn(
                loc,
                BlockDisplay.class,
                (display) -> {
                    display.setBlock(blockData);
                }
        );
        if (delay > 0)
            Bukkit.getScheduler().runTaskLater(Shotcave.instance, blockDisplay::remove, delay);

        return blockDisplay;
    }

    public static BlockDisplay spawnFloatingBlockDisplay(Location loc, Material block, int delay) {
        return spawnFloatingBlockDisplay(loc, Bukkit.createBlockData(block), delay);
    }

    public static BlockDisplay spawnFollowingBlockDisplay(IGameEntity followed, Vector3d offset, Material material, Consumer<Entity> updateFunc) {
        return spawnFollowingBlockDisplay(followed, offset, Bukkit.createBlockData(material), updateFunc);
    }

    public static BlockDisplay spawnFollowingBlockDisplay(IGameEntity followed, Vector3d offset, BlockData blockData, Consumer<Entity> updateFunc) {
        BlockDisplay blockDisplay = spawnFloatingBlockDisplay(followed.getEntity().getLocation(), blockData, -1);
        if (blockDisplay == null)
            return null;
        new FollowRunnable(blockDisplay, followed, offset, updateFunc);
        return blockDisplay;
    }

    private static class FollowRunnable extends BukkitRunnable {
        private static final List<FollowValues> followingTexts = new ArrayList<>();

        public FollowRunnable(Entity entity, IGameEntity follow, Vector3d offset, Consumer<Entity> consumer) {
            FollowValues followValues = new FollowValues(entity, follow, offset, consumer);

            followingTexts.add(followValues);
            if (followingTexts.size() == 1)
                this.runTaskTimer(Shotcave.instance, 0, 1);
        }

        private static Location getOffsetLocation(IGameEntity follow, Vector3d offset) {
            Location loc = follow.getEntity().getLocation();
            loc.add(offset.x, offset.y, offset.z);
            return loc;
        }

        @Override
        public void run() {
            for (int i = 0; i < followingTexts.size(); i++) {
                FollowValues followValues = followingTexts.get(i);
                Entity entity = followValues.follower;
                IGameEntity follow = followValues.followed;
                Vector3d offset = followValues.offset;
                Consumer<Entity> consumer = followValues.consumer;

                if (follow == null || follow.isDead()) {
                    if (entity != null && !entity.isDead())
                        entity.remove();
                    i--;
                    followingTexts.remove(followValues);
                    continue;
                }

                if (offset != null) {
                    entity.teleport(getOffsetLocation(follow, offset));
                }
                consumer.accept(entity);

                if (follow.isDead()) {
                    if (!entity.isDead())
                        entity.remove();
                    i--;
                    followingTexts.remove(followValues);
                }

                if (entity.isDead()) {
                    entity.remove();
                    followingTexts.remove(followValues);
                }
            }

            if (followingTexts.isEmpty())
                this.cancel();
        }

        private record FollowValues(Entity follower, IGameEntity followed, Vector3d offset, Consumer<Entity> consumer) {
        }
    }
}
