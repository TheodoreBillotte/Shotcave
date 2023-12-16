package fr.theobosse.shotcave.ui.menu;

import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

public class UIButton extends UIArea {
    private Runnable onClick;

    public UIButton(ItemStack itemStack) {
        this(0, 0, 1, 1, itemStack, null);
    }

    public UIButton(ItemStack itemStack, Runnable onClick) {
        this(0, 0, 1, 1, itemStack, onClick);
    }

    public UIButton(int x, int y, ItemStack itemStack, Runnable onClick) {
        this(x, y, 1, 1, itemStack, onClick);
    }
    public UIButton(int x, int y, ItemStack itemStack) {
        this(x, y, 1, 1, itemStack, null);
    }

    public UIButton(int x, int y, int w, int h, ItemStack itemStack) {
        this(x, y, w, h, itemStack, null);
    }
    public UIButton(int x, int y, int w, int h, ItemStack itemStack, Runnable onClick) {
        super(x, y, w, h, itemStack);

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
