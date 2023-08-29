package fr.theobosse.roguelike.tools;

import com.ibm.icu.impl.coll.CollationLoader;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.StringUtil;
import org.bukkit.util.Vector;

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
}
