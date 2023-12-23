package fr.theobosse.shotcave.object.entity.module;

import fr.theobosse.shotcave.api.event.entities.GameEntitySpawnEvent;
import fr.theobosse.shotcave.api.object.entity.module.GameEntityModule;
import fr.theobosse.shotcave.tool.ConfigUtils;
import fr.theobosse.shotcave.tool.ItemBuilder;
import fr.theobosse.shotcave.variables.ConfigurationContext;
import fr.theobosse.shotcave.variables.VariablesPackage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

public class ItemDisplayEntityModule extends GameEntityModule {
    private ItemStack item;
    private Vector3f translation;
    private Vector3f scale;
    private boolean visible;

    public ItemDisplayEntityModule(ConfigurationContext section) {
        super(section);
    }

    @Override
    public void onLoad() {
        ConfigurationSection section = getSection().getConfigurationSection();

        if (!section.isConfigurationSection("item"))
            this.item = new ItemStack(Material.BARRIER);
        else
            this.item = new ItemBuilder(section.getConfigurationSection("item")).getItem();

        this.translation = ConfigUtils.getVector3f(section.getConfigurationSection("translation"));
        this.scale = ConfigUtils.getVector3f(section.getConfigurationSection("scale"));
        this.visible = section.getBoolean("visible", true);
    }

    @Override
    public void onSpawn(GameEntitySpawnEvent event, VariablesPackage variablesPackage) {
        if (!(event.getGameEntity().getEntity() instanceof ItemDisplay display))
            return;

        display.setItemStack(item);
        display.setTransformation(
                new Transformation(
                        translation,
                        display.getTransformation().getLeftRotation(),
                        scale,
                        display.getTransformation().getRightRotation()
                )
        );
        display.setVisibleByDefault(visible);
    }
}
