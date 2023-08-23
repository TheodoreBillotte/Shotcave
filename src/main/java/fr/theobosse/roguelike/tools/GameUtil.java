package fr.theobosse.roguelike.tools;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class GameUtil {
  static double maxRaytraceDistance = 32;

  public static Location findLowestSolidBlock(Location location) {
    World world = location.getWorld();
    assert world != null;
    RayTraceResult result =
        world.rayTraceBlocks(location, new Vector(0, -1, 0),
                             maxRaytraceDistance, FluidCollisionMode.NEVER);
    if (result != null)
      return result.getHitPosition().toLocation(world);
    return location;
  }
}
