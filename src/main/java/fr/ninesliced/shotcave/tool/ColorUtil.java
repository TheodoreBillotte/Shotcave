package fr.ninesliced.shotcave.tool;

import org.bukkit.Color;

import java.util.Map;

public class ColorUtil {
    private static final Map<String, Color> NAMED = Map.ofEntries(
            Map.entry("AQUA",   Color.AQUA),
            Map.entry("BLACK",  Color.BLACK),
            Map.entry("BLUE",   Color.BLUE),
            Map.entry("FUCHSIA",Color.FUCHSIA),
            Map.entry("GRAY",   Color.GRAY),
            Map.entry("GREEN",  Color.GREEN),
            Map.entry("LIME",   Color.LIME),
            Map.entry("MAROON", Color.MAROON),
            Map.entry("NAVY",   Color.NAVY),
            Map.entry("OLIVE",  Color.OLIVE),
            Map.entry("ORANGE", Color.ORANGE),
            Map.entry("PURPLE", Color.PURPLE),
            Map.entry("RED",    Color.RED),
            Map.entry("SILVER", Color.SILVER),
            Map.entry("TEAL",   Color.TEAL),
            Map.entry("WHITE",  Color.WHITE),
            Map.entry("YELLOW", Color.YELLOW)
    );

    public static Color fromString(String nameOrHex) {
        if (nameOrHex == null)
            return Color.WHITE;
        String key = nameOrHex.trim().toUpperCase();

        if (NAMED.containsKey(key))
            return NAMED.get(key);
        return parseHex(key);
    }

    private static Color parseHex(String hex) {
        hex = hex.replace("#", "");
        if (hex.length() != 6)
            throw new IllegalArgumentException("Expected RRGGBB");
        int r = Integer.parseInt(hex.substring(0,2), 16);
        int g = Integer.parseInt(hex.substring(2,4), 16);
        int b = Integer.parseInt(hex.substring(4,6), 16);
        return Color.fromRGB(r, g, b);
    }
}
