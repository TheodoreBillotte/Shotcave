package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.DyeColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Shulker;

public class ColorableEntityModule extends GameEntityModule {

    private DyeColor color;

    public ColorableEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        DyeColor c;
        String colorStr = getSection().getString("color", null);
        if (colorStr == null)
            c = null;
        else
            try {
                c = DyeColor.valueOf(colorStr.toUpperCase());
            } catch (Exception ignored) {
                c = null;
                LoggerUtil.warning("ColorableEntityModule :: Color " + colorStr + " not found");
            }
        this.color = c;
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
