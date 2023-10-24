package fr.theobosse.shotcave.tools;

import fr.theobosse.shotcave.api.entities.IGameAlly;
import fr.theobosse.shotcave.api.entities.IGameEnemy;
import fr.theobosse.shotcave.api.entities.IGameLivingEntity;
import fr.theobosse.shotcave.api.manager.EntityManager;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.StringUtil;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class GameUtil {
    static final double maxRaytraceDistance = 32;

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
     * @param damager The player
     * @param victim The victim
     * @return The location of the damage or `null` if no point was found
     */
    @Nullable
    public static Location raytraceDamageLocation(LivingEntity damager, Entity victim) {
        RayTraceResult result = damager.getWorld().rayTraceEntities(
                damager.getEyeLocation(), damager.getEyeLocation().getDirection(), 5, 0, (ent) -> (ent == victim)
        );
        if (result != null) {
            return result.getHitPosition().toLocation(damager.getWorld());
        }
        return null;
    }

    public static Location getLocationPointingAt(Location inputLoc, Entity nearbyEnt) {
        Vector direction = nearbyEnt.getLocation().toVector().clone().subtract(inputLoc.toVector().clone());
        if (!direction.isZero())
            direction = direction.normalize();
        else
            direction = new Vector(1, 0, 0);
        return inputLoc.clone().setDirection(direction);
    }

    public static IGameAlly getNearestAttackableAlly(Entity entity, double range) {
        IGameAlly nearest = null;
        double nearestDist = Double.POSITIVE_INFINITY;

        for (Entity nearbyEnt: entity.getNearbyEntities(range, range, range)) {
            IGameLivingEntity nearbyGameEnt = EntityManager.getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameAlly ally) || !ally.isAlive())
                continue;

            double distSqr = nearbyEnt.getLocation().distanceSquared(entity.getLocation());

            if (distSqr < nearestDist) {
                nearest = ally;
                nearestDist = distSqr;
            }
        }
        return nearest;
    }

    public static IGameEnemy getNearestAttackableEnemy(Entity entity, double range)
    {
        IGameEnemy nearest = null;
        double nearestDist = Double.POSITIVE_INFINITY;

        for (Entity nearbyEnt: entity.getNearbyEntities(range, range, range)) {
            IGameLivingEntity nearbyGameEnt = EntityManager.getGameLivingEntity(nearbyEnt);
            if (!(nearbyGameEnt instanceof IGameEnemy enemy) || !nearbyGameEnt.isAlive())
                continue;

            double distSqr = nearbyEnt.getLocation().distanceSquared(entity.getLocation());

            if (distSqr < nearestDist) {
                nearest = enemy;
                nearestDist = distSqr;
            }
        }
        return nearest;
    }
}
