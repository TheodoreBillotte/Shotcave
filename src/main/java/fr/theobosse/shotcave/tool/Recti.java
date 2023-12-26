package fr.theobosse.shotcave.tool;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import java.util.function.Consumer;

public class Recti {
    private Vector2i a;
    private Vector2i b;

    public Recti(Vector2i a, Vector2i b) {
        this.a = a;
        this.b = b;
    }

    public Recti(int x, int y, int w, int h) {
        this.a = new Vector2i(x, y);
        this.b = new Vector2i(x + w, y + h);
    }

    @Contract("_, _, _, _ -> new")
    public static @NotNull Recti fromBounds(int ax, int ay, int bx, int by) {
        return new Recti(new Vector2i(ax, ay), new Vector2i(bx, by));
    }

    // TODO remove this and only use isPointIn (this is SCOTCH!!!)
    public boolean containsInclusive(int x, int y) {
        return (a.x <= x && x <= b.x) && (a.y <= y && y <= b.y);
    }
    public boolean contains(int x, int y) {
        return (a.x <= x && x < b.x) && (a.y <= y && y < b.y);
    }

    public int width() {
        return this.b.x - this.a.x;
    }
    public int height() {
        return this.b.y - this.a.y;
    }

    public int getX() {
        return this.a.x;
    }
    public int getY() {
        return this.a.y;
    }

    public Vector2i getA() {
        return a;
    }
    public Vector2i getB() {
        return b;
    }
    public Vector2i a() {
        return a;
    }
    public Vector2i b() {
        return b;
    }

    public Vector2i position() {
        return new Vector2i(a.x, a.y);
    }
    public void setPosition(Vector2i position) {
        int diffX = position.x - this.a.x;
        int diffY = position.y - this.a.y;
        this.a.x = position.x();
        this.a.y = position.y();
        this.b.x += diffX;
        this.b.y += diffY;
    }

    public void setWidth(int w) {
        this.b.x = this.a.x + w;
    }
    public void addWidth(int w) {
        this.b.x = this.b.x + w;
    }
    public void setHeight(int h) {
        this.b.y = this.a.y + h;
    }
    public void addHeight(int h) {
        this.b.y = this.b.y + h;
    }

    public void setSize(Vector2i size) {
        this.b.x = this.a.x + size.x();
        this.b.y = this.b.y + size.y();
    }

    public Vector2i size() {
        return new Vector2i(width(), height());
    }

    public void iterate(Consumer<Vector2i> func) {
        for (int ix = a.x(); ix < b.x(); ix++) {
            for (int iy = a.y(); iy < b.y(); iy++) {
                func.accept(new Vector2i(ix, iy));
            }
        }
    }

    public int area() {
        return width() * height();
    }
}
