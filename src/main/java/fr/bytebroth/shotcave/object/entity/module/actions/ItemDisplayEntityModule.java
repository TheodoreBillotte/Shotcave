package fr.bytebroth.shotcave.object.entity.module.actions;

import fr.bytebroth.shotcave.api.event.entities.GameEntityEvent;
import fr.bytebroth.shotcave.api.object.entity.module.GameEntityModule;
import fr.bytebroth.shotcave.tool.ItemBuilder;
import fr.bytebroth.shotcave.variables.ConfigurationContext;
import fr.bytebroth.shotcave.variables.VariablesPackage;
import fr.bytebroth.shotcave.variables.types.BillboardResult;
import fr.bytebroth.shotcave.variables.types.BooleanResult;
import fr.bytebroth.shotcave.variables.types.Vector3fResult;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;

public class ItemDisplayEntityModule extends GameEntityModule {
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

    @Override
    public void action(GameEntityEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof ItemDisplay display))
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
