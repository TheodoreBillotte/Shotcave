package fr.ninesliced.shotcave.variables;

import fr.ninesliced.shotcave.tool.LoggerUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.PlaceholderAPIPlugin;
import org.bukkit.Bukkit;
import org.codehaus.janino.ExpressionEvaluator;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VariableParser {
    private static final PlaceholderAPIPlugin PLACEHOLDER_API_PLUGIN = (PlaceholderAPIPlugin) Bukkit.getPluginManager().getPlugin("PlaceholderAPI");
    private static final Pattern PATTERN = Pattern.compile("\\{([^{}]+)}");
    
    // Cache for compiled expressions
    private static final Map<String, CompiledExpression> expressionCache = new ConcurrentHashMap<>();
    
    public static CompiledExpression getCompiledExpression(String value) {
        if (value == null || value.isEmpty())
            return new CompiledExpression(value);
        return expressionCache.computeIfAbsent(value, CompiledExpression::new);
    }
    
    public static boolean isStatic(String value) {
        if (value == null || value.isEmpty())
            return true;
        return !PATTERN.matcher(value).find();
    }
    
    /**
     * Pre-compiles a set of expressions for later use
     * @param expressions Map of expression names to their string values
     * @return Map of expression names to compiled expressions
     */
    public static Map<String, CompiledExpression> preCompile(Map<String, String> expressions) {
        Map<String, CompiledExpression> compiled = new ConcurrentHashMap<>();
        for (Map.Entry<String, String> entry : expressions.entrySet()) {
            compiled.put(entry.getKey(), getCompiledExpression(entry.getValue()));
        }
        return compiled;
    }
    
    /**
     * Clear the expression cache
     */
    public static void clearCache() {
        expressionCache.clear();
    }
    
    /**
     * Represents a pre-compiled expression that can be evaluated multiple times
     * with different variable packages.
     */
    public static class CompiledExpression {
        private final String originalExpression;
        private final boolean containsVariables;
        private final boolean containsJaninoExpression;
        private ExpressionEvaluator compiledEvaluator;
        
        public CompiledExpression(String expression) {
            this.originalExpression = expression;
            this.containsVariables = expression != null && PATTERN.matcher(expression).find();
            this.containsJaninoExpression = expression != null && (
                expression.contains("+") || expression.contains("-") || expression.contains("*") ||
                expression.contains("/") || expression.contains("(") || expression.contains("==") ||
                expression.contains("!=") || expression.contains("<") || expression.contains(">") ||
                expression.contains("<=") || expression.contains(">=") || expression.contains("&&") ||
                expression.contains("||") || expression.contains("!"));

            // Pre-compile the Janino expression if it doesn't contain variables
            if (!containsVariables && containsJaninoExpression) {
                compileJaninoExpression(expression);
            }
        }
        
        private void compileJaninoExpression(String expr) {
            try {
                compiledEvaluator = new ExpressionEvaluator();
                compiledEvaluator.setExpressionType(String.class);
                compiledEvaluator.cook("String.valueOf(" + expr + ")");
            } catch (Exception e) {
                LoggerUtil.warning("Failed to pre-compile expression: " + expr + ", reason: " + e.getMessage());
                compiledEvaluator = null;
            }
        }
        
        public String evaluate(VariablesPackage variablesPackage) {
            if (!containsVariables) {
                // For static expressions, evaluate with Janino if needed
                if (containsJaninoExpression) {
                    return evaluateJaninoExpression(originalExpression);
                }
                return originalExpression;
            }
            
            // For expressions with variables, replace variables first
            String result = originalExpression;
            String previousResult = null;
            int iterations = 0;
            
            // Limit iterations to avoid infinite loops
            while (!result.equals(previousResult) && iterations < 10) {
                previousResult = result;
                result = replaceVariables(result, variablesPackage);
                iterations++;
            }
            
            // After variables are replaced, evaluate with Janino if needed
            if (containsJaninoExpression || result.contains("+") || 
                result.contains("-") || result.contains("*") || 
                result.contains("/") || result.contains("(")) {
                return evaluateJaninoExpression(result);
            }
            
            return result;
        }
        
        private String replaceVariables(String value, VariablesPackage variablesPackage) {
            StringBuilder result = new StringBuilder();
            Matcher matcher = PATTERN.matcher(value);
            int lastEnd = 0;
            
            while (matcher.find()) {
                result.append(value, lastEnd, matcher.start());
                String variable = matcher.group(1);
                VariableValue variableValue = variablesPackage.getValue(variable);
                
                if (variableValue != null && variableValue.getString() != null) {
                    result.append(variableValue.getString());
                } else {
                    result.append(matcher.group(0)); // Keep original if not found
                }
                
                lastEnd = matcher.end();
            }
            
            result.append(value, lastEnd, value.length());
            String resolvedValue = result.toString();
            
            // Apply PlaceholderAPI if available
            if (PLACEHOLDER_API_PLUGIN != null) {
                resolvedValue = PlaceholderAPI.setBracketPlaceholders(null, resolvedValue);
            }
            
            return resolvedValue;
        }
        
        private String evaluateJaninoExpression(String expr) {
            try {
                if (compiledEvaluator != null) {
                    // Use pre-compiled evaluator if available
                    return (String) compiledEvaluator.evaluate(new Object[]{});
                } else {
                    // Create a new evaluator
                    ExpressionEvaluator ee = new ExpressionEvaluator();
                    ee.setExpressionType(String.class);
                    ee.cook("String.valueOf(" + expr + ")");
                    return (String) ee.evaluate(new Object[]{});
                }
            } catch (Exception e) {
                LoggerUtil.warning("Invalid expression: String.valueOf(" + expr + "), reason: " + e.getMessage());
                return expr;
            }
        }
        
        public String getOriginalExpression() {
            return originalExpression;
        }
        
        public boolean containsVariables() {
            return containsVariables;
        }
    }
}
