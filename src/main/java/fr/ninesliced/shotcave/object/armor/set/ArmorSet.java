package fr.ninesliced.shotcave.object.armor.set;

import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import org.bukkit.configuration.ConfigurationSection;

public class ArmorSet extends ModuleContainer implements IArmorSet {
    private final ConfigurationSection section;

    private final String id;
    private final ArmorSetStep[] steps;
    private final PropertyWrapper propertyWrapper;

    public ArmorSet(ConfigurationSection section) {
        this.section = section;
        this.id = section.getName();
        this.propertyWrapper = new PropertyWrapper(section.getConfigurationSection("properties"));

        this.steps = new ArmorSetStep[4];
        for (int i = 0; i < 4; i++) {
            ConfigurationSection stepSection = section.getConfigurationSection(String.valueOf(i + 1));
            this.steps[i] = new ArmorSetStep(stepSection, this, i + 1);
        }
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public ArmorSetStep[] getStep() {
        return this.steps;
    }

    @Override
    public ArmorSetStep getStep(int step) {
        if (step < 0 || step >= this.steps.length)
            return null;
        return this.steps[step];
    }

    @Override
    public PropertyWrapper getPropertyWrapper() {
        return this.propertyWrapper;
    }

    @Override
    public ConfigurationSection getSection() {
        return this.section;
    }
}
