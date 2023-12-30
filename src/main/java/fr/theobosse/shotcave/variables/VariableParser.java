package fr.theobosse.shotcave.variables;

import fr.theobosse.shotcave.tool.LoggerUtil;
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

            if (PLACEHOLDER_API_PLUGIN != null)
                value = new CharsReplacer(Replacer.Closure.BRACKET).apply(value, null, PLACEHOLDER_API_PLUGIN.getLocalExpansionManager()::getExpansion);
            if (!value.equals(unmodifiedValue))
                value = parse(value, variablesPackage);
        }
        ExpressionEvaluator ee = new ExpressionEvaluator();
        ee.setExpressionType(String.class);
        try {
            ee.cook("String.valueOf(" + value + ")");
            return (String) ee.evaluate(new Object[]{});
        } catch (Exception e) {
            LoggerUtil.warning(e.getMessage());
            return value;
        }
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
