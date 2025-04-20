package fr.ninesliced.shotcave.object.module.actions;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.object.weapon.bullet.Bullet;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.FloatResult;
import fr.ninesliced.shotcave.variables.types.SoundCategoryResult;
import fr.ninesliced.shotcave.variables.types.SoundResult;
import fr.ninesliced.shotcave.variables.types.StringResult;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;

import java.util.Locale;

public class SoundEntityModule extends GameAction {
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
    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        Location location;
        if (object instanceof IGameEntity entity)
            location = entity.getEntity().getLocation();
        else if (object instanceof Bullet bullet)
            location = bullet.getLocation();
        else
            return;

        if (location.getWorld() == null)
            return;

        Sound sound = this.sound.get(variablesPackage);
        SoundCategory category = this.category.get(variablesPackage);
        float volume = this.volume.get(variablesPackage);
        float pitch = this.pitch.get(variablesPackage);

        if (sound == null) {
            String soundName = this.soundName.get(variablesPackage).toLowerCase(Locale.ROOT);
            if (category == null)
                location.getWorld().playSound(location, soundName, volume, pitch);
            else
                location.getWorld().playSound(location, soundName, category, volume, pitch);
        } else {
            if (category == null)
                location.getWorld().playSound(location, sound, volume, pitch);
            else
                location.getWorld().playSound(location, sound, category, volume, pitch);
        }
    }
}
