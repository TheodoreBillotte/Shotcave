package fr.ninesliced.shotcave.ui.element;

import org.joml.Vector2i;

public class UIScrollable extends UIElement {
    private UIElement content;
    private boolean vertical;
    private Vector2i pageNumber = new Vector2i(0, 0);

    public UIScrollable(UIContext context, int x, int y, int w, int h) {
        this(context, x, y, w, h, null, false);
    }
    public UIScrollable(UIContext context, int x, int y, int w, int h, UIElement page) {
        this(context, x, y, w, h, page, false);
    }

    public UIScrollable(UIContext context, int x, int y, int w, int h, UIElement page, boolean vertical) {
        super(context, x, y, w, h);
        this.content = page;
        this.vertical = vertical;

        this.addChild(page);
    }

    @Override
    public void init() {}

    @Override
    public void draw() {}

    public void setPage(int index) {
        if (this.vertical) {
            this.content.setPosition(new Vector2i(0, -index * this.getHeight()));
        } else {
            this.content.setPosition(new Vector2i(-index * this.getWidth(), 0));
        }
        this.getContext().draw();
    }
    public int getCurrentPage() {
        if (this.vertical) {
            return -(this.content.getY() / this.getHeight());
        } else {
            return -(this.content.getX() / this.getWidth());
        }
    }

    public int getNumberOfPages() {
        if (this.vertical) {
            return (int) Math.ceil((double) this.content.getHeight() / (double) this.getHeight());
        } else {
            return (int) Math.ceil((double) this.content.getWidth() / (double) this.getWidth());
        }
    }

    public boolean canFlipToNextPage() {
        return (this.getCurrentPage() < this.getNumberOfPages()-1);
    }
    public boolean canFlipToPrevPage() {
        return (this.getCurrentPage() > 0);
    }
    public void nextPage() {
        if (this.canFlipToNextPage())
            this.setPage(getCurrentPage() + 1);
    }

    public void prevPage() {
        if (this.canFlipToPrevPage())
            this.setPage(getCurrentPage() - 1);
    }

    public UIElement getContent() {
        return content;
    }
}
