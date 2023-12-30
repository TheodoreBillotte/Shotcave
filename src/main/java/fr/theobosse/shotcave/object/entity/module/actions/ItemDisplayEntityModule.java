package fr.theobosse.shotcave.object.entity.module.actions;

import fr.theobosse.shotcave.api.event.entities.GameEntityEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.tool.ItemBuilder;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import fr.theobosse.shotcave.variables.types.BillboardResult;
import fr.theobosse.shotcave.variables.types.BooleanResult;
import fr.theobosse.shotcave.variables.types.Vector3fResult;
import org.bukkit.Material;
import org.bukkit.entity.Display;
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
