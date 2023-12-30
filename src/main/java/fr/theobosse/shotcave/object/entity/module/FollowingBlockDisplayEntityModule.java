package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityUpdateModule;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.LoggerUtil;
import fr.theobosse.shotcave.ui.FloatingDisplay;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.util.Transformation;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class FollowingBlockDisplayEntityModule extends GameEntityUpdateModule {
    private Vector3d offset;
    private Material material;

    public FollowingBlockDisplayEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.material = Material.getMaterial(getSection().getString("material", "").toUpperCase());
        this.offset = ConfigUtils.getVector3d(getSection().getConfigurationSection("offset"));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        Entity entity = event.getGameEntity().getEntity();

        FloatingDisplay.spawnFollowingBlockDisplay(
                event.getGameEntity(),
                new Vector3d(0, entity.getHeight()/2, 0),
                material,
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
}
