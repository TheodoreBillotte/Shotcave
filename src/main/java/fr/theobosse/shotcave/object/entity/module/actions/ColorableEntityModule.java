package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.DyeColorResult;
import org.bukkit.entity.Entity;
import org.bukkit.material.Colorable;

public class ColorableEntityModule extends GameEntityModule {

    private DyeColorResult color;

    public ColorableEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.color = section.getDyeColor("color");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (color == null)
            return;
        Entity entity = event.getGameEntity().getEntity();
        if (entity instanceof Colorable colorable)
            colorable.setColor(color.get(variablesPackage));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}
