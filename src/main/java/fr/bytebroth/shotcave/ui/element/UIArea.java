package fr.bytebroth.shotcave.ui.element;

import fr.bytebroth.shotcave.tool.DataContainer;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public class UIArea extends UIDiv {
    private ItemStack itemStack;
    private DataContainer itemData;
    public UIArea(UIContext context, ItemStack itemStack) {
        this(context, 0, 0, 1, 1, itemStack);
    }
    public UIArea(UIContext context, Material material) {
        this(context, 0, 0, 1, 1, material);
    }
    public UIArea(UIContext context, int x, int y, Material material) {
        this(context, x, y, 1, 1, new ItemStack(material));
    }
    public UIArea(UIContext context, int x, int y, ItemStack itemStack) {
        this(context, x, y, 1, 1, itemStack);
    }
    public UIArea(UIContext context, int x, int y, int w, int h, Material material) {
        this(context, x, y, w, h, new ItemStack(material));
    }

    public UIArea(UIContext context, int x, int y, int w, int h, ItemStack itemStack) {
        super(context, x, y, w, h);

        if (itemStack != null) {
            this.itemStack = itemStack.clone();
            this.markItemAsUI();
        } else {
            this.itemStack = null;
            this.itemData = null;
        }
    }

    private void markItemAsUI() {
        if (this.itemStack == null) {
            this.itemData = null;
            return;
        }
        this.itemData = new DataContainer(this.itemStack);
        this.itemData.setBoolean("ui-element", true);
        this.itemData.setInt("ui-id", this.getId());
    }

    public void draw() {
        this.drawRect(this.getRect(), this.getItemStack());
    }

    @Override
    public void init() {
//        if (this.getItemData() == null)
//            return;
//        this.getItemData().setInt("ui-id", this.getId());
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public void setItemStack(@Nullable ItemStack itemStack) {
        this.itemStack = itemStack;
        if (itemStack != null) {
            this.itemStack = itemStack.clone();
        }
        this.markItemAsUI();
    }

    public DataContainer getItemData() {
        return this.itemData;
    }
}
