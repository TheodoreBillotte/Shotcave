package fr.theobosse.roguelike.translation;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.io.File;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;

public class Text {

    public static ArrayList<String> languageIds = new ArrayList<>();
    public static HashMap<String, Language> languages = new HashMap<>();

    public static String currentLanguageId;
    public static Language currentLanguage;

    public static void registerTranslationFile(String languageId) {
        RogueLike.instance.saveResource("lang/" + languageId + ".yml", true);
        languageIds.add(languageId);
        Configs.register("lang/" + languageId);
    }

    public static void load(String defaultLanguageId) {
        languages = new HashMap<>();
        for (String languageId: languageIds) {
            ConfigurationSection langConfig = Configs.getConfig("lang/" + languageId);
            if (langConfig == null) {
                DebugUtil.warning("Text.load: config file for '" + languageId + "' doesn't exist.");
                continue;
            }
            languages.put(languageId, new Language(languageId, langConfig));
        }

        currentLanguageId = defaultLanguageId;
        currentLanguage = languages.get(defaultLanguageId);
        if (currentLanguage == null) {
            DebugUtil.warning("Text.load: no file provided for default language '" + currentLanguageId + "'. Please create a file as lang/" + currentLanguageId + ".yml");
        }

        // TODO: check for missing translations, warn the console & default to defaultLanguage
    }

    public static String get(String textId) {
        String text = currentLanguage.get(textId);
        if (text == null) {
            DebugUtil.warning("Text.get: failed getting translation id '" + textId + "' for language '" + currentLanguageId + "'.");
            return textId; // TODO: default to defaultLanguage
        }

        return text;
    }

    public static String format(String textId, Object... args) {
        String placeholderText = get(textId);

        return MessageFormat.format(placeholderText, args);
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
            DebugUtil.warning("Text.setLanguage: no language called '" + languageId + "' exists.");
            return;
        }
        currentLanguageId = languageId;
        currentLanguage = language;
    }
}
