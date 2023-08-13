package fr.theobosse.roguelike.translation;

import java.util.HashMap;
import org.bukkit.configuration.ConfigurationSection;

public class Language {
  private HashMap<String, String> fields;
  private ConfigurationSection configurationSection;

  public Language(String langaugeId, ConfigurationSection configSection) {
    this.fields = new HashMap<>();
    for (String textId : configSection.getKeys(true)) {
      String text = configSection.getString(textId);
      if (text != null)
        this.fields.put(textId, text);
    }
  }

  public String get(String textId) { return this.fields.get(textId); }
}
