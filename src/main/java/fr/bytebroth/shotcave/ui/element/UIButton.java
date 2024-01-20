package fr.bytebroth.shotcave.ui.element;

import fr.bytebroth.shotcave.tool.LoggerUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class UIButton extends UIArea {
    private Runnable onClick;

    public UIButton(UIContext context, ItemStack itemStack) {
        this(context, 0, 0, 1, 1, itemStack, null);
    }

    public UIButton(UIContext context, ItemStack itemStack, Runnable onClick) {
        this(context, 0, 0, 1, 1, itemStack, onClick);
    }

    public UIButton(UIContext context, int x, int y, ItemStack itemStack) {
        this(context, x, y, 1, 1, itemStack, null);
    }
    public UIButton(UIContext context, int x, int y, Material material) {
        this(context, x, y, 1, 1, new ItemStack(material), null);
    }

    public UIButton(UIContext context, int x, int y, ItemStack itemStack, Runnable onClick) {
        this(context, x, y, 1, 1, itemStack, onClick);
    }
    public UIButton(UIContext context, int x, int y, Material material, Runnable onClick) {
        this(context, x, y, 1, 1, new ItemStack(material), onClick);
    }

    public UIButton(UIContext context, int x, int y, int w, int h, ItemStack itemStack) {
        this(context, x, y, w, h, itemStack, null);
    }
    public UIButton(UIContext context, int x, int y, int w, int h, Material material) {
        this(context, x, y, w, h, new ItemStack(material), null);
    }

    public UIButton(UIContext context, int x, int y, int w, int h, Material material, Runnable onClick) {
        this(context, x, y, w, h, new ItemStack(material), onClick);
    }
    public UIButton(UIContext context, int x, int y, int w, int h, ItemStack itemStack, Runnable onClick) {
        super(context, x, y, w, h, itemStack);

        this.onClick = onClick;
    }

    public Runnable getOnClick() {
        return onClick;
    }

    public void setOnClick(Runnable onClick) {
        this.onClick = onClick;
    }

    public void onClick() {
        this.onClick.run();
    }
}
