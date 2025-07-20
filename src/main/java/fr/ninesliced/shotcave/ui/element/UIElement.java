package fr.ninesliced.shotcave.ui.element;

import fr.ninesliced.shotcave.tool.Recti;
import fr.ninesliced.shotcave.tool.UIUtil;
import org.bukkit.inventory.ItemStack;
import org.joml.Vector2i;

import javax.annotation.Nullable;
import java.util.ArrayList;

public abstract class UIElement {
    private static long nextId = 0;

    private final UIContext context;
    private long id;
    private Recti rect;
    private ArrayList<UIElement> children;
    private UIElement parent;
    private Runnable preDraw = () -> {};

    public UIElement(UIContext context, int x, int y, int w, int h) {
        this.id = nextId++;
        this.rect = new Recti(x, y, w, h);
        this.context = context;

        this.children = new ArrayList<>();
        context.addElement(this);
    }

    public Vector2i getPosition() {
        return this.rect.position();
    }
    public void setPosition(Vector2i position) {
        this.rect.setPosition(position);
    }

    public abstract void init();

    public abstract void draw();
    public void setPreDraw(Runnable func) {
        this.preDraw = func;
    }
    public Runnable getPreDraw() {
        return this.preDraw;
    }
    public void preDraw() {
        this.preDraw.run();
    }

    ////////

    public Recti getRect() {
        return rect;
    }

    public int getX() {
        return this.rect.a().x();
    }
    public int getY() {
        return this.rect.a().y();
    }

    public Vector2i getSize() {
        return this.rect.size();
    }
    public int getWidth() {
        return this.rect.width();
    }
    public int getHeight() {
        return this.rect.height();
    }
    public int getArea() {
        return this.rect.area();
    }

    public void setSize(Vector2i size) {
        this.rect.setSize(size);
    }

    //////////

    //TODO throw exception if has not been assigned to a screen yet
    public UIContext getContext() {
        return context;
    }

    public long getId() {
        return id;
    }

    public ArrayList<UIElement> getChildren() {
        return children;
    }

    /**
     * Adds a child to this element then returns it.
     * @param child The {@link UIElement} to add as a child
     * @return The added element
     */
    public <T extends UIElement> T addChild(T child) {
        this.context.addElement(child);

        child.setParent(this);
        this.children.add(child);
        return child;
    }

    ///////////

    public void setSlot(int x, int y, @Nullable ItemStack itemStack) {
        if (!this.rect.contains(x, y))
            return;
        if (this.parent == null) {
            if (itemStack == null)
                return;

            int slot = UIUtil.positionToSlot(new Vector2i(this.getX() + x, this.getY() + y));
            this.context.getInventory().setItem(slot, itemStack);
            return;
        }
        this.parent.setSlot(parent.getX()+ x, parent.getY()+ y, itemStack);
    }

    public void drawRect(Recti rect, ItemStack itemStack) {
        rect.iterate((pos) -> {
            this.setSlot(pos.x, pos.y, itemStack);
        });
    }

    public void setParent(UIElement parent) {
        this.parent = parent;
    }
}
