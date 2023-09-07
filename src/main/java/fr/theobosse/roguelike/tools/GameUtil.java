package fr.theobosse.roguelike.tools;

import com.ibm.icu.impl.coll.CollationLoader;
import fr.theobosse.roguelike.game.GamePlayer;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Bee;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.StringUtil;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Debug;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class GameUtil {
    static double maxRaytraceDistance = 32;

    public static Location findLowestSolidBlock(Location location) {
        World world = location.getWorld();
        assert world != null;
        RayTraceResult result = world.rayTraceBlocks(location, new Vector(0, -1, 0), maxRaytraceDistance, FluidCollisionMode.NEVER);
        if (result != null)
            return result.getHitPosition().toLocation(world);
        return location;
    }

    public static String formatTimeMillis(double timeMillis) {
        double secs = timeMillis/1000;
        String secsStr = String.valueOf(((int) Math.floor(secs)) % 60);
        return (int) Math.floor(secs/60) + ":" + (secsStr.length() == 1 ? ("0" + secsStr) : secsStr);
    }

    public static List<String> getCommandCompletions(String arg, String... possibilities) {
        return getCommandCompletions(arg, new ArrayList<>(List.of(possibilities)));
    }

    public static List<String> getCommandCompletions(String arg, Collection<String> possibilities) {
        return getCommandCompletions(arg, new ArrayList<>(possibilities));
    }

    public static List<String> getCommandCompletions(String arg, ArrayList<String> possibilities) {
        ArrayList<String> completions = new ArrayList<>();
        StringUtil.copyPartialMatches(arg, possibilities, completions);
        Collections.sort(completions);
        return completions;
    }

    /**
     * Does a raytrace to determine the location of melee damage on a specific entity
     * @param player The player
     * @param victim The victim
     * @return The location of the damage or `null` if no point was found
     */
    @Nullable
    public static Location raytraceDamageLocation(Player player, Entity victim) {
        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), player.getEyeLocation().getDirection(), 5, 0, (ent) -> (ent == victim)
        );
        if (result != null) {
            return result.getHitPosition().toLocation(player.getWorld());
        }
        return null;
    }

    public static Location getLocationPointingAt(Location inputLoc, Entity nearbyEnt) {
        Vector direction = nearbyEnt.getLocation().toVector().clone().subtract(inputLoc.toVector().clone());
        if (!direction.isZero())
            direction = direction.normalize();
        else
            direction = new Vector(1, 0, 0);
        Location outputDir = inputLoc.clone().setDirection(direction);
        return outputDir;
    }

    public static Player getNearestAttackablePlayer(Entity entity, double range) {
        Player nearest = null;
        double nearestDist = Double.POSITIVE_INFINITY;
        for (Entity nearbyEnt: entity.getNearbyEntities(range, range, range)) {
            if (!(nearbyEnt instanceof Player player))
                continue;
            if (!GamePlayer.isAttackable(player))
                continue;
            double distSqr = player.getLocation().distanceSquared(entity.getLocation());
            if (distSqr > range*range)
                continue;

            if (distSqr < nearestDist) {
                nearest = player;
                nearestDist = distSqr;
            }
        }
        return nearest;
    }
}
