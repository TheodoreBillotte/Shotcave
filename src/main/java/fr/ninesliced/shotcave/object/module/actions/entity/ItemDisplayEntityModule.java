package fr.ninesliced.shotcave.object.module.actions.entity;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.module.GameAction;
import fr.ninesliced.shotcave.api.object.module.IModularObject;
import fr.ninesliced.shotcave.tool.ItemBuilder;
import fr.ninesliced.shotcave.variables.ConfigurationContext;
import fr.ninesliced.shotcave.variables.VariablesPackage;
import fr.ninesliced.shotcave.variables.types.BillboardResult;
import fr.ninesliced.shotcave.variables.types.BooleanResult;
import fr.ninesliced.shotcave.variables.types.Vector3fResult;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;

public class ItemDisplayEntityModule extends GameAction {
    private ItemStack item;
    private Vector3fResult translation;
    private Vector3fResult scale;
    private BooleanResult visible;
    private BillboardResult billboard;

    public ItemDisplayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationContext section = getSection();

        if (!section.getConfigurationSection().isConfigurationSection("item"))
            this.item = new ItemStack(Material.BARRIER);
        else
            this.item = new ItemBuilder(section.getConfigurationSection().getConfigurationSection("item")).getItem();

        this.translation = section.getVector3f("translation");
        this.scale = section.getVector3f("scale");
        this.visible = section.getBoolean("visible", true);
        this.billboard = section.getBillboard("billboard");
    }

    public void action(GameEvent event, VariablesPackage variablesPackage, IModularObject object) {
        if (!(object instanceof IGameEntity gameEntity) || !(gameEntity.getEntity() instanceof ItemDisplay display))
            return;

        display.setItemStack(item);
        display.setTransformation(
                new Transformation(
                        translation.get(variablesPackage),
                        display.getTransformation().getLeftRotation(),
                        scale.get(variablesPackage),
                        display.getTransformation().getRightRotation()
                )
        );
        display.setBillboard(billboard.get(variablesPackage));
        display.setVisibleByDefault(visible.get(variablesPackage));
    }
}
