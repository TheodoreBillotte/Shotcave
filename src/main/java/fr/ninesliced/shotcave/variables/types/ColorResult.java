package fr.ninesliced.shotcave.variables.types;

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
            this.rawValueA = new IntResult(section, "a", defaultValue.getAlpha());
            this.rawValueR = new IntResult(section, "r", defaultValue.getRed());
            this.rawValueG = new IntResult(section, "g", defaultValue.getGreen());
            this.rawValueB = new IntResult(section, "b", defaultValue.getBlue());
            return;
        }

        this.rawValueColor = new StringResult(section, key, Integer.toHexString(defaultValue.asARGB()).toUpperCase());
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
            java.awt.Color c = java.awt.Color.getColor(color);
            if (c == null)
                return defaultValue;
            return Color.fromARGB(c.getAlpha(), c.getRed(), c.getGreen(), c.getBlue());
        }
    }
}
