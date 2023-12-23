package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public class SoundEntityModule extends GameEntityModule {
    private SoundCategory category;
    private Sound sound;

    private String soundName;
    private float volume;
    private float pitch;

    public SoundEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();
        this.soundName = section.getString("sound", "ENTITY_CAT_DEATH");
        try {
            this.sound = Sound.valueOf(soundName.toUpperCase());
        } catch (Exception e) {
            this.sound = null;
        }

        try {
            this.category = SoundCategory.valueOf(section.getString("category", "NULL").toUpperCase());
        } catch (Exception e) {
            this.category = null;
        }

        this.volume = (float) section.getDouble("volume", 1);
        this.pitch = (float) section.getDouble("pitch", 1);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        Entity entity = event.getGameEntity().getEntity();
        if (sound == null) {
            if (category == null)
                entity.getWorld().playSound(entity.getLocation(), soundName, volume, pitch);
            else
                entity.getWorld().playSound(entity.getLocation(), soundName, category, volume, pitch);
        } else {
            if (category == null)
                entity.getWorld().playSound(entity.getLocation(), sound, volume, pitch);
            else
                entity.getWorld().playSound(entity.getLocation(), sound, category, volume, pitch);
        }
    }
}
