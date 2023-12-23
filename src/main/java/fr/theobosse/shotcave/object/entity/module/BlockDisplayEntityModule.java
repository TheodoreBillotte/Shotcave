package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

public class BlockDisplayEntityModule extends GameEntityModule {
    private Material material;
    private Vector3f translation;
    private Vector3f scale;
    private boolean visible;

    public BlockDisplayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        this.material = Material.getMaterial(section.getString("material", "").toUpperCase());
        this.translation = ConfigUtils.getVector3f(section.getConfigurationSection("translation"));
        this.scale = ConfigUtils.getVector3f(section.getConfigurationSection("scale"));
        this.visible = section.getBoolean("visible", true);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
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
