package fr.theobosse.shotcave.variables;

import fr.theobosse.shotcave.tool.LoggerUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.PlaceholderAPIPlugin;
import me.clip.placeholderapi.expansion.manager.LocalExpansionManager;
import me.clip.placeholderapi.replacer.CharsReplacer;
import me.clip.placeholderapi.replacer.Replacer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.codehaus.janino.ExpressionEvaluator;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.regex.Pattern;

public class VariableParser {
    private static final PlaceholderAPIPlugin PLACEHOLDER_API_PLUGIN = (PlaceholderAPIPlugin) Bukkit.getPluginManager().getPlugin("PlaceholderAPI");
    private static final Pattern PATTERN = Pattern.compile("\\{([^{}]+)}");

    public static String parse(String value, VariablesPackage variablesPackage) {
        if (value == null)
            return null;
        if (value.isEmpty())
            return value;

        String unmodifiedValue = value;

        if (PATTERN.matcher(value).find()) {
            value = PATTERN.matcher(value).replaceAll(matchResult -> {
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

            if (PLACEHOLDER_API_PLUGIN != null)
                value = PlaceholderAPI.setBracketPlaceholders(null, value);
            if (!value.equals(unmodifiedValue))
                value = parse(value, variablesPackage);
        }
        ExpressionEvaluator ee = new ExpressionEvaluator();
        ee.setExpressionType(String.class);
        try {
            ee.cook("String.valueOf(" + value + ")");
            return (String) ee.evaluate(new Object[]{});
        } catch (Exception e) {
            LoggerUtil.warning("Invalid expression: String.valueOf(" + value + "), reason: " + e.getMessage());
            return value;
        }
    }

    public static boolean isStatic(String value) {
        if (value == null)
            return true;
        if (value.isEmpty())
            return true;
        return !PATTERN.matcher(value).find();
    }
}
