package fr.ninesliced.shotcave.object.entity.module.actions;

import fr.ninesliced.shotcave.api.event.entities.GameEntityEvent;
import fr.ninesliced.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.ninesliced.shotcave.api.object.entity.module.entity.GameEntityModule;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.MaterialResult;
import fr.ninesliced.shotcave.variables.types.Vector3fResult;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;

public class BlockDisplayEntityModule extends GameEntityModule {
    private MaterialResult material;
    private Vector3fResult translation;
    private Vector3fResult scale;
    private BooleanResult visible;

    public BlockDisplayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        this.material = section.getMaterial("material", Material.STONE);
        this.translation = section.getVector3f("translation");
        this.scale = section.getVector3f("scale");
        this.visible = section.getBoolean("visible", true);
    }

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof BlockDisplay display))
            return;

        display.setBlock(Bukkit.createBlockData(material.get(variablesPackage)));
        Transformation transformation = display.getTransformation();
        display.setTransformation(
                new Transformation(
                        translation.get(variablesPackage),
                        transformation.getLeftRotation(),
                        scale.get(variablesPackage),
                        transformation.getRightRotation()
                )
        );
        display.setVisibleByDefault(visible.get(variablesPackage));
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        action(event, variablesPackage);
    }
}
