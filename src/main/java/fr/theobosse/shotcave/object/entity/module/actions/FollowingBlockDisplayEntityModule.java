package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.ui.FloatingDisplay;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.MaterialResult;
import fr.theobosse.shotcave.variables.types.Vector3dResult;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.util.Transformation;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class FollowingBlockDisplayEntityModule extends GameEntityUpdateModule {
    private Vector3dResult offset;
    private MaterialResult material;

    public FollowingBlockDisplayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();
        this.material = section.getMaterial("material", Material.STONE);
        this.offset = section.getVector3d("offset");
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        Entity entity = event.getGameEntity().getEntity();

        FloatingDisplay.spawnFollowingBlockDisplay(
                event.getGameEntity(),
                offset.get(variablesPackage),
                material.get(variablesPackage),
                (e -> {
                    float width = (float) entity.getWidth() + 0.05f;
                    float height = (float) entity.getHeight();
                    if (!(e instanceof BlockDisplay display)) {
                        return;
                    }
                    display.setTransformation(new Transformation(
                            new Vector3f(-width/2, -width/2 + height/2, -width/2),
                            display.getTransformation().getLeftRotation(),
                            new Vector3f(width, width, width),
                            display.getTransformation().getRightRotation()
                    ));
                })
        );
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}
