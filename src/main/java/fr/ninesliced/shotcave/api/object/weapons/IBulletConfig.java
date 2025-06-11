package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import org.bukkit.configuration.ConfigurationSection;

public interface IBulletConfig {

    PropertyWrapper getProperties();

    ConfigurationSection getSection();

    String getId();

}
