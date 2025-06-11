package fr.ninesliced.shotcave.object.weapon.bullet;

import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.api.object.weapons.IBulletConfig;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import org.bukkit.configuration.ConfigurationSection;

public class BulletConfig extends ModuleContainer implements IBulletConfig {
    private final PropertyWrapper properties;
    private final ConfigurationSection section;
    private final String id;

    public BulletConfig(ConfigurationSection section) {
        this.id = section.getName();
        this.properties = new PropertyWrapper(section.getConfigurationSection("properties"));
        this.section = section;
    }

    public PropertyWrapper getProperties() {
        return properties;
    }

    public ConfigurationSection getSection() {
        return section;
    }

    public String getId() {
        return id;
    }
}
