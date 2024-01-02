package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.FloatResult;
import fr.bytebroth.shotcave.variables.types.SoundCategoryResult;
import fr.bytebroth.shotcave.variables.types.SoundResult;
import fr.bytebroth.shotcave.variables.types.StringResult;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;

public class SoundEntityModule extends GameEntityModule {
    private SoundCategoryResult category;
    private SoundResult sound;

    private StringResult soundName;
    private FloatResult volume;
    private FloatResult pitch;

    public SoundEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.soundName = section.getString("sound", "ENTITY_CAT_DEATH");
        this.sound = section.getSound("sound");
        this.category = section.getSoundCategory("category");

        this.volume = section.getFloat("volume", 1);
        this.pitch = section.getFloat("pitch", 1);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        Entity entity = event.getGameEntity().getEntity();
        Sound sound = this.sound.get(variablesPackage);
        SoundCategory category = this.category.get(variablesPackage);
        float volume = this.volume.get(variablesPackage);
        float pitch = this.pitch.get(variablesPackage);

        if (sound == null) {
            String soundName = this.soundName.get(variablesPackage);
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
