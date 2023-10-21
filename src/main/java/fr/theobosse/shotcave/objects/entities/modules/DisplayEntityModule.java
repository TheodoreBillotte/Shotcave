package fr.theobosse.shotcave.objects.entities.modules;

import fr.theobosse.shotcave.api.entities.modules.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.tools.ConfigUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

public class DisplayEntityModule extends GameEntityModule {
    private final Material material;
    private final Vector3f translation;
    private final Vector3f scale;
    private final boolean visible;

    public DisplayEntityModule(ConfigurationSection section) {
        super(section);

        this.material = Material.getMaterial(section.getString("material", "").toUpperCase());
        this.translation = ConfigUtils.getVector3f(section.getConfigurationSection("translation"));
        this.scale = ConfigUtils.getVector3f(section.getConfigurationSection("scale"));
        this.visible = section.getBoolean("visible", true);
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
