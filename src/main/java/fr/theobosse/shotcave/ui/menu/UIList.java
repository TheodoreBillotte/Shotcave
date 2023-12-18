package fr.theobosse.shotcave.ui.menu;

import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;

public class UIList extends UIElement {
    private ArrayList<UIElement> items;
    private boolean vertical;
    private Vector2i cursorPos = new Vector2i(0, 0);
    private Vector2i itemSize;

    public UIList(UIContext context, int x, int y, int w, int h) {
        this(context, x, y, w, h, new Vector2i(1, 1),false);
    }
    public UIList(UIContext context, int x, int y, int w, int h, Vector2i itemSize) {
        this(context, x, y, w, h, itemSize,false);
    }

    public UIList(UIContext context, int x, int y, int w, int h, boolean vertical) {
        this(context, x, y, w, h, new Vector2i(1, 1), vertical);
    }

    public UIList(UIContext context, int x, int y, int w, int h, Vector2i itemSize, boolean vertical) {
        super(context, x, y, w, h);
        this.items = new ArrayList<>();
        this.itemSize = itemSize;
        this.vertical = vertical;
    }

    @Override
    public void init() {

    }

    @Override
    public void draw() {

    }

    public ArrayList<UIElement> getItems() {
        return items;
    }

    public void setItems(ArrayList<UIElement> items) {
        this.items = items;
    }

    public void addItem(UIElement item) {
        this.items.add(item);
        item.setPosition(this.cursorPos);
        this.addChild(item);

        this.updateCursor();
    }

    private void updateCursor() {
        if (this.vertical) {
            if (this.cursorPos.y() + this.itemSize.y() >= this.getHeight()) {
                this.cursorPos.y = 0;
                this.cursorPos.x += this.itemSize.x();
            } else {
                this.cursorPos.y += this.itemSize.y();
            }
        } else {
            if (this.cursorPos.x() + this.itemSize.x() >= this.getWidth()) {
                this.cursorPos.x = 0;
                this.cursorPos.y += this.itemSize.y();
            } else {
                this.cursorPos.x += this.itemSize.x();
            }
        }
    }

    public void addItems(ArrayList<UIElement> itemList) {
        itemList.forEach(this::addItem);
    }
}
