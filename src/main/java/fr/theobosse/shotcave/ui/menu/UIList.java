package fr.theobosse.shotcave.ui.menu;

import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import java.util.ArrayList;

public class UIList extends UIElement {
    private ArrayList<UIElement> items;
    private boolean vertical;
    private Vector2i cursorPos = new Vector2i(0, 0);
    private int currentLineHeight = 1;

    public UIList(UIContext context, int x, int y, int w, int h) {
        this(context, x, y, w, h, false);
    }

    public UIList(UIContext context, int x, int y, int w, int h, boolean vertical) {
        super(context, x, y, w, h);
        this.items = new ArrayList<>();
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
        addItem(item, false);
    }
    public void addItem(UIElement item, boolean print) {
        if (print)
            LoggerUtil.broadcast("  v cursorpos " + this.cursorPos.x + ", " + this.cursorPos.y);
        this.preUpdateCursor(item);
        if (print)
            LoggerUtil.broadcast("  > cursorpos " + this.cursorPos.x + ", " + this.cursorPos.y);

        this.items.add(item);
        this.addChild(item);
        item.setPosition(this.cursorPos);

        this.updateCursor(item);
        if (print)
            LoggerUtil.broadcast("  ^ cursorpos " + this.cursorPos.x + ", " + this.cursorPos.y);
    }

    private void newLine() {
        if (!this.vertical) {
            // Newline
            this.cursorPos.x = 0;
            this.cursorPos.y += this.currentLineHeight;
        } else {
            // Newline
            this.cursorPos.y = 0;
            this.cursorPos.x += this.currentLineHeight;
        }
        this.currentLineHeight = 1;
    }

    private void preUpdateCursor(UIElement item) {
        Vector2i itemSize = item.getSize();
        if (!this.vertical ) {
            if (this.cursorPos.x() + itemSize.x() > this.getWidth()) {
                this.newLine();
            }
        } else {
            if (this.cursorPos.y() + itemSize.y() > this.getHeight()) {
                this.newLine();
            }
        }
    }

    private void updateCursor(UIElement item) {
        Vector2i itemSize = item.getSize();
        if (!this.vertical) {
            this.currentLineHeight = Math.max(this.currentLineHeight, itemSize.y);
            this.cursorPos.x += itemSize.x();
            this.getRect().setHeight(Math.max(this.getRect().height(), item.getRect().b().y));
        } else {
            this.currentLineHeight = Math.max(this.currentLineHeight, itemSize.x);
            this.cursorPos.y += itemSize.y();
            this.getRect().setWidth(Math.max(this.getRect().width(), item.getRect().b().x));
        }
    }

    public void addItems(ArrayList<UIElement> itemList) {
        itemList.forEach(this::addItem);
    }

    public Vector2i getCursorPos() {
        return cursorPos;
    }
}
