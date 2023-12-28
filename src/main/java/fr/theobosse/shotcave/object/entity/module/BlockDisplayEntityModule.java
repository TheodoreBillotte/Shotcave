package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.tool.ConfigUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

public class BlockDisplayEntityModule extends GameEntityModule {
    private Material material;
    private Vector3f translation;
    private Vector3f scale;
    private Display.Billboard billboard;
    private boolean visible;

    public BlockDisplayEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.material = Material.getMaterial(getSection().getString("material", "").toUpperCase());
        this.translation = ConfigUtils.getVector3f(getSection().getConfigurationSection("translation"));
        this.scale = ConfigUtils.getVector3f(getSection().getConfigurationSection("scale"));
        this.visible = getSection().getBoolean("visible", true);
        this.billboard = Display.Billboard.valueOf(getSection().getString("billboard", "FIXED").toUpperCase());
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event) {
        if (!(event.getGameEntity().getEntity() instanceof BlockDisplay display))
            return;

        display.setBlock(Bukkit.createBlockData(material));
        Transformation transformation = display.getTransformation();
        display.setTransformation(
                new Transformation(
                        translation,
                        transformation.getLeftRotation(),
                        scale,
                        transformation.getRightRotation()
                )
        );
        display.setVisibleByDefault(visible);
        display.setBillboard(billboard);
    }
}
