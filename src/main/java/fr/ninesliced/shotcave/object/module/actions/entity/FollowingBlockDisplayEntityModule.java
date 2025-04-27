package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.ui.FloatingDisplay;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.MaterialResult;
import fr.ninesliced.shotcave.variables.types.Vector3dResult;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

public class FollowingBlockDisplayEntityModule extends GameAction {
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

    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof IGameEntity gameEntity))
            return;

        Entity entity = gameEntity.getEntity();

        FloatingDisplay.spawnFollowingBlockDisplay(
                gameEntity,
                offset.get(variablesPackage),
                material.get(variablesPackage),
                (e -> {
                    float width = (float) entity.getWidth() + 0.05f;
                    float height = (float) entity.getHeight();
                    if (!(e instanceof BlockDisplay display))
                        return;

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
