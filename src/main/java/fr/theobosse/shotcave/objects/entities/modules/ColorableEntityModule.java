package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Shulker;

public class ColorableEntityModule extends GameEntityModule {

    private final DyeColor color;

    public ColorableEntityModule(ConfigurationSection section) {
        super(section);

        Color c = section.getColor("color", null);
        if (c == null)
            this.color = null;
        else
            this.color = DyeColor.getByColor(c);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (color == null)
            return;
        Entity entity = event.getGameEntity().getEntity();
        if (entity instanceof Shulker shulker)
            shulker.setColor(color);
        if (entity instanceof Sheep sheep)
            sheep.setColor(color);
    }

    public DyeColor getColor() {
        return color;
    }
}
