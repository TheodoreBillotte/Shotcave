package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.module.GameEntityModule;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.Vector3dResult;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_21_R3.entity.CraftDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.joml.Vector3d;

public class OnGroundEntityModule extends GameEntityModule {
    private Vector3dResult offset;

    public OnGroundEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.offset = section.getVector3d("");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        IGameConfigurableEntity gameEntity = event.getGameEntity();
        Entity entity = gameEntity.getEntity();

        Location sourceLoc = GameUtil.findLowestSolidBlock(entity.getLocation().clone());
        Vector3d offset = this.offset.get(variablesPackage);
        sourceLoc.add(offset.x, offset.y, offset.z);
        if (entity instanceof ItemDisplay display)
            display.setTeleportDuration(10);
        entity.teleport(sourceLoc);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}