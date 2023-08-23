package fr.theobosse.roguelike.ui;

import fr.theobosse.roguelike.RogueLike;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.scheduler.BukkitRunnable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class DisplayText {

    public static ArmorStand spawnFloatingText(Location loc, String text) {
        return spawnFloatingText(loc, text, 0.0);
    }

    public static ArmorStand spawnFloatingText(Location loc, String text, double randomAmount) {
        return spawnFloatingText(loc, text, randomAmount, -1);
    }

    public static ArmorStand spawnFloatingText(Location loc, String text, double randomAmount, int delay) {
        if (loc.getWorld() == null)
            return null;
        Random rnd = new Random();
        ArmorStand armorStand = (ArmorStand) loc.getWorld().spawnEntity(loc.clone().add(
                        randomAmount * (rnd.nextDouble() * 2 - 1),
                        randomAmount * (rnd.nextDouble() * 2 - 1) + 2,
                        randomAmount * (rnd.nextDouble() * 2 - 1)
                ),
                EntityType.ARMOR_STAND
        );
        armorStand.setVisible(false);
        armorStand.setCustomName(text);
        if (!text.equals("")) armorStand.setCustomNameVisible(true);
        armorStand.setGravity(false);
        armorStand.setMarker(true);

        if (delay > 0)
            Bukkit.getScheduler().runTaskLater(RogueLike.instance, armorStand::remove, delay);
        return armorStand;
    }

    public static ArmorStand spawnFollowingText(Entity follow, Vector3d offset, String text, Consumer<ArmorStand> consumer) {
        ArmorStand as = spawnFloatingText(follow.getLocation(), text, 0.0);
        if (as == null)
            return null;
        new FollowRunnable(as, follow, offset, consumer);
        return as;
    }

    public static ArmorStand spawnFollowingText(Entity follow, Vector3d offset, String text) {
        return spawnFollowingText(follow, offset, text, as -> {
        });
    }

    private static class FollowRunnable extends BukkitRunnable {

        private static final List<FollowValues> followingTexts = new ArrayList<>();

        public FollowRunnable(ArmorStand as, Entity follow, Vector3d offset, Consumer<ArmorStand> consumer) {
            FollowValues followValues = new FollowValues(as, follow, offset, consumer);

            followingTexts.add(followValues);
            if (followingTexts.size() == 1)
                this.runTaskTimer(RogueLike.instance, 0, 1);
        }

        private static Location getOffsetLocation(Entity follow, Vector3d offset) {
            Location loc = follow.getLocation();
            loc.add(offset.x, offset.y, offset.z);
            return loc;
        }

        @Override
        public void run() {
            for (int i = 0; i < followingTexts.size(); i++) {
                FollowValues followValues = followingTexts.get(i);
                ArmorStand as = followValues.as;
                Entity follow = followValues.follow;
                Vector3d offset = followValues.offset;
                Consumer<ArmorStand> consumer = followValues.consumer;

                if (follow == null || follow.isDead()) {
                    if (as != null && !as.isDead())
                        as.remove();
                    i--;
                    followingTexts.remove(followValues);
                    continue;
                }

                as.teleport(getOffsetLocation(follow, offset));
                consumer.accept(as);

                if (follow.isDead()) {
                    if (!as.isDead())
                        as.remove();
                    i--;
                    followingTexts.remove(followValues);
                }

                if (as.isDead()) {
                    as.remove();
                    followingTexts.remove(followValues);
                }
            }

            if (followingTexts.size() == 0)
                this.cancel();
        }

        private record FollowValues(ArmorStand as, Entity follow, Vector3d offset, Consumer<ArmorStand> consumer) {
        }
    }
}
