package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.game.GamePlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;
import org.joml.Vector3f;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class TextUtil {
    private static final String[] colorCodes = {"§0", "§1", "§2", "§3", "§4", "§5", "§6", "§7", "§8", "§9", "§a", "§b", "§c", "§d", "§e", "§f"};

    public static String formatGamePlayerList(List<GamePlayer> gamePlayers) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < gamePlayers.size()-1; i++) {
            GamePlayer gamePlayer = gamePlayers.get(i);
            stringBuilder.append(gamePlayer.getOfflinePlayer().getName());
            stringBuilder.append(", ");
        }
        stringBuilder.append(gamePlayers.get(gamePlayers.size()-1).getOfflinePlayer().getName());
        return stringBuilder.toString();
    }

    public static ArrayList<Location> getCoordinateList(String str, World world) {
        String[] coords = str.split(";");

        if (str.isEmpty())
            return new ArrayList<>();
        ArrayList<Location> coordsArrList = new ArrayList<>();
        for (String coordStr: coords) {
            Location location = textToLocation(coordStr, world);
            if (location != null) {
                coordsArrList.add(location);
            } else {
                LoggerUtil.warning("TextUtil.getCoordinateList: invalid argument '" + str + "'.");
            }
        }

        return coordsArrList;
    }

    public static Location textToLocation(String coordStr, World world) {
        String[] xyz = coordStr.split(",");
        if (xyz.length != 3) {
            LoggerUtil.warning("TextUtil.textToLocation: invalid coordinates: '" + coordStr);
            return null;
        }
        return new Location(world, Double.parseDouble(xyz[0]), Double.parseDouble(xyz[1]), Double.parseDouble(xyz[2]));
    }

    public static String locationToText(Location loc) {
        return loc.getX() + "," + loc.getY() + "," + loc.getZ();
    }

    public static String coordinateListToString(Collection<Location> collection) {
        StringBuilder stringBuilder = new StringBuilder();

        boolean separator = false;
        for (Location loc: collection) {
            if (separator)
                stringBuilder.append(";");
            stringBuilder.append(locationToText(loc));
            separator = true;
        }

        if (stringBuilder.isEmpty())
            return "";
        return stringBuilder.toString();
    }

    public static String getColorPrefix(int i) {
        if (i < 0 || i >= colorCodes.length)
            return "";
        return colorCodes[i];
    }

    public static String vec3iToString(Vector3i vec) {
        return "(" + vec.x + ", " + vec.y + ", " + vec.z + ")";
    }

    public static String vectorToString(Vector vec) {
        return "(" + vec.getX() + ", " + vec.getY() + ", " + vec.getZ() + ")";
    }

    public static String vec3fToString(Vector3f vector) {
        return "(" + vector.x + ", " + vector.y + ", " + vector.z + ")";
    }
}
