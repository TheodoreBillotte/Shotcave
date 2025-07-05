package fr.ninesliced.shotcave.object.chemistry;

import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.api.object.module.ModuleContainer;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class GameEffect extends ModuleContainer implements IGameEffect {

    private final ConfigurationSection section;
    private final List<String> elements;
    private final int interval;
    private final Material block;

    public GameEffect(ConfigurationSection section) {
        this.section = section;
        this.interval = section.getInt("interval", 20);
        this.elements = section.getStringList("elements");
        this.block = Material.getMaterial(section.getString("block", "AIR").toUpperCase());
    }

    @Override
    public String getId() {
        return section.getName();
    }

    @Override
    public int getInterval() {
        return interval;
    }

    @Override
    public List<String> getElements() {
        return this.elements;
    }

    @Override
    public Material getBlock() {
        return this.block;
    }

    @Override
    public ConfigurationSection getSection() {
        return section;
    }
}
