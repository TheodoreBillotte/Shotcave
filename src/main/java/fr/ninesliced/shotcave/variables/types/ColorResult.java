package fr.ninesliced.shotcave.variables.types;

import fr.ninesliced.shotcave.tool.ColorUtil;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import org.bukkit.Color;
import org.bukkit.configuration.ConfigurationSection;

public class ColorResult {

    private final boolean isRGB;
    private final Color defaultValue;
    private IntResult rawValueA;
    private IntResult rawValueR;
    private IntResult rawValueG;
    private IntResult rawValueB;

    private StringResult rawValueColor;

    public ColorResult(ConfigurationSection section, String key, Color defaultValue) {
        this.defaultValue = defaultValue;
        if (section.contains(key) && section.isConfigurationSection(key)) {
            section = section.getConfigurationSection(key);
            this.isRGB = true;
            this.rawValueA = new IntResult(section, "a", defaultValue != null ? defaultValue.getAlpha() : 255);
            this.rawValueR = new IntResult(section, "r", defaultValue != null ? defaultValue.getRed() : 0);
            this.rawValueG = new IntResult(section, "g", defaultValue != null ? defaultValue.getGreen() : 0);
            this.rawValueB = new IntResult(section, "b", defaultValue != null ? defaultValue.getBlue() : 0);
            return;
        }

        this.rawValueColor = new StringResult(section, key, defaultValue != null ? Integer.toHexString(defaultValue.asARGB()).toUpperCase() : null);
        this.isRGB = false;
    }

    public Color get(VariablesPackage variablesPackage) {
        if (isRGB) {
            int a = rawValueA.get(variablesPackage);
            int r = rawValueR.get(variablesPackage);
            int g = rawValueG.get(variablesPackage);
            int b = rawValueB.get(variablesPackage);
            return Color.fromARGB(a, r, g, b);
        } else {
            String color = rawValueColor.get(variablesPackage);
            if (color == null || color.isEmpty())
                return defaultValue;
            return ColorUtil.fromString(color.toUpperCase());
        }
    }
}
