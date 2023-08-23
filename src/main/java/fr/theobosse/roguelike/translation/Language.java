package fr.theobosse.roguelike.translation;

import java.util.HashMap;
import org.bukkit.configuration.ConfigurationSection;

public class Language {
  private final HashMap<String, String> fields;
  private ConfigurationSection configurationSection;
  private final String id;

  public Language(String langaugeId, ConfigurationSection configSection) {
    this.id = langaugeId;
    this.fields = new HashMap<>();
    for (String textId : configSection.getKeys(true)) {
      String text = configSection.getString(textId);
      if (text != null)
        this.fields.put(textId, text);
    }
  }

  public String get(String textId) { return this.fields.get(textId); }

  public ConfigurationSection getConfigurationSection() {
    return configurationSection;
  }

  public HashMap<String, String> getFields() { return fields; }

  public String getId() { return id; }
}
