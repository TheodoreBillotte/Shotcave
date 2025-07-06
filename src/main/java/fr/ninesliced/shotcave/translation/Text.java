package fr.ninesliced.shotcave.translation;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.config.PluginConfig;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.io.File;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class Text {

    public static final ArrayList<String> languageIds = new ArrayList<>();
    public static HashMap<String, Language> languages = new HashMap<>();

    public static String currentLanguageId;
    public static Language currentLanguage;
    public static String defaultLanguageId;
    public static Language defaultLanguage;

    public static void registerTranslations() {
        File langFolder = new File(Shotcave.instance.getDataFolder(), "lang");
        if (!langFolder.exists()) {
            LoggerUtil.warning("Text.registerTranslations: lang folder doesn't exist. Creating it...");
            if (!langFolder.mkdirs()) {
                LoggerUtil.warning("Text.registerTranslations: failed to create lang folder.");
                return;
            }

            registerTranslationFile("en");
            return;
        }

        File[] files = langFolder.listFiles();
        if (files == null) {
            LoggerUtil.warning("Text.registerTranslations: failed to list files in lang folder.");
            return;
        }

        for (File file: files) {
            if (file.getName().endsWith(".yml")) {
                String languageId = file.getName().replace(".yml", "");
                registerTranslationFile(languageId);
            }
        }
    }

    public static void registerTranslationFile(String languageId) {
        Shotcave.instance.saveResource("lang/" + languageId + ".yml", true);
        languageIds.add(languageId);
        Configs.register("lang/" + languageId);
    }

    public static void load() {
        LoggerUtil.info("loading translations...");
        String defLanguageId = PluginConfig.getConfig().getLanguage();
        languages = new HashMap<>();

        for (String languageId: languageIds) {
            ConfigurationSection langConfig = Configs.getConfig("lang/" + languageId);
            if (langConfig == null) {
                LoggerUtil.warning("config file for '" + languageId + "' doesn't exist.");
                continue;
            }
            languages.put(languageId, new Language(languageId, langConfig));
        }

        defaultLanguageId = defLanguageId;
        defaultLanguage = languages.get(defLanguageId);
        currentLanguageId = defLanguageId;
        currentLanguage = languages.get(defLanguageId);
        if (currentLanguage == null) {
            LoggerUtil.warning("Text.load: no file provided for default language '" + currentLanguageId + "'. Please create a file as lang/" + currentLanguageId + ".yml");
        }

        verifyMissingTranslations(defaultLanguageId);
        LoggerUtil.info("Text.load: translations loaded.");
    }

    private static void verifyMissingTranslations(String defaultLangId) {
        Language defLang = languages.get(defaultLangId);
        for (Language lang: languages.values()) {
            int missingFieldNumber = 0;
            for (String textId: defLang.getFields().keySet()) {
                if (lang != defLang && !lang.getFields().containsKey(textId)) {
                    missingFieldNumber++;
                }
            }
            if (missingFieldNumber > 0) {
                LoggerUtil.warning("Text.verifyMissingTranslations: " + missingFieldNumber + " missing translation" + (missingFieldNumber > 1 ? "s" : "") + " for language '"+ lang.getId() +"'");
            }
        }
    }

    public static String get(String textId) {
        if (textId == null || textId.isEmpty())
            return "";

        String text = currentLanguage.get(textId);
        if (text != null) {
            return text;
        }

        text = defaultLanguage.get(textId);
        return Objects.requireNonNullElse(text, textId);
    }

    public static String format(String textId, Object... args) {
        String placeholderText = get(textId);
        return MessageFormat.format(placeholderText.replaceAll("'", "''"), args);
    }

    public static boolean contains(String textId) {
        if (textId == null || textId.isEmpty())
            return false;

        if (currentLanguage.contains(textId)) {
            return true;
        }

        return defaultLanguage.contains(textId);
    }

    public static boolean configContains(String s) {
        if (s == null || s.isEmpty())
            return false;

        if (currentLanguage.getConfigurationSection() != null && currentLanguage.getConfigurationSection().contains(s)) {
            return true;
        }

        return defaultLanguage.getConfigurationSection() != null && defaultLanguage.getConfigurationSection().contains(s);
    }

    public static void sendMessage(Player player, String textId) {
        player.sendMessage(get(textId));
    }

    public static void sendMessageFormat(Player player, String textId, Object... args) {
        player.sendMessage(format(textId, args));
    }

    public static void setLanguage(String languageId) {
        Language language = languages.get(languageId);
        if (language == null) {
            LoggerUtil.warning("Text.setLanguage: no language called '" + languageId + "' exists.");
            return;
        }
        currentLanguageId = languageId;
        currentLanguage = language;
    }

    public static boolean hasLanguage(String languageId) {
        return languages.containsKey(languageId);
    }
}
