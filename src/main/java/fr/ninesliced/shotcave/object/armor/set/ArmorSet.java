package fr.ninesliced.shotcave.object.armor.set;

import fr.ninesliced.shotcave.api.object.armor.set.IArmorSet;
import org.bukkit.configuration.ConfigurationSection;

public class ArmorSet implements IArmorSet {
    private final String id;
    private final ArmorSetStep[] steps;
    private final ArmorSetStep defaultStep;

    public ArmorSet(ConfigurationSection section) {
        this.id = section.getName();

        this.steps = new ArmorSetStep[5];
        for (int i = 0; i < 5; i++) {
            ConfigurationSection stepSection = section.getConfigurationSection(String.valueOf(i));
            this.steps[i] = new ArmorSetStep(stepSection, this);
        }

        this.defaultStep = new ArmorSetStep(section.getConfigurationSection("default"), this);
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
    public ArmorSetStep getDefaultStep() {
        return this.defaultStep;
    }

    @Override
    public ArmorSetStep getStep(int step) {
        if (step < 0 || step >= this.steps.length)
            return null;
        return this.steps[step];
    }
}
