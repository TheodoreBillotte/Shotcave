package fr.theobosse.shotcave.variables;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;

import java.util.regex.Pattern;

public class VariableParser {
    private static final boolean isPlaceholderAPIEnabled = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;

    public static String parse(String value, VariablesPackage variablesPackage) {
        if (value == null)
            return null;
        if (value.isEmpty())
            return value;

        String unmodifiedValue = value;

        Pattern pattern = Pattern.compile("\\{[a-zA-Z0-9_-]+}");
        if (pattern.matcher(value).find()) {
            value = pattern.matcher(value).replaceAll(matchResult -> {
                String variable = matchResult.group();
                variable = variable.substring(1, variable.length() - 1);
                VariableValue variableValue = variablesPackage.getValue(variable);
                if (variableValue == null)
                    return matchResult.group();
                String result = variableValue.getValue();
                if (result == null)
                    return matchResult.group();
                return result;
            });

            if (isPlaceholderAPIEnabled)
                value = PlaceholderAPI.setBracketPlaceholders(null, value);
            if (!value.equals(unmodifiedValue))
                value = parse(value, variablesPackage);
        }
        return value;
    }

    public static boolean isStatic(String value) {
        if (value == null)
            return true;
        if (value.isEmpty())
            return true;
        Pattern pattern = Pattern.compile("\\{[a-zA-Z0-9_-]+}");
        return !pattern.matcher(value).find();
    }
}
