package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.objects.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.tools.ConfigUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

public class DisplayEntityModule extends GameEntityModule {
    private Material material;
    private Vector3f translation;
    private Vector3f scale;
    private boolean visible;

    public DisplayEntityModule(ConfigurationSection section) {
        super(section);
    }

    @Override
    public void onLoad() {
        this.material = Material.getMaterial(getSection().getString("material", "").toUpperCase());
        this.translation = ConfigUtils.getVector3f(getSection().getConfigurationSection("translation"));
        this.scale = ConfigUtils.getVector3f(getSection().getConfigurationSection("scale"));
        this.visible = getSection().getBoolean("visible", true);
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
    }
}
