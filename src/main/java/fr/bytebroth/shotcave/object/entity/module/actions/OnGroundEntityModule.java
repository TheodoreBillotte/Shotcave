package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.bytebroth.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.tool.GameUtil;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.Vector3dResult;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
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

        Location sourceLoc = GameUtil.findLowestSolidBlock(entity.getLocation());
        Vector3d offset = this.offset.get(variablesPackage);
        sourceLoc.add(offset.x, offset.y, offset.z);
        entity.teleport(sourceLoc);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}
