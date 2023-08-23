package fr.theobosse.roguelike.tools;

import org.joml.Vector2i;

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

    public static Recti fromBounds(int ax, int ay, int bx, int by) {
        return new Recti(new Vector2i(ax, ay), new Vector2i(bx, by));
    }

    public boolean isPointIn(int x, int y) {
        return (a.x <= x && x <= b.x) && (a.y <= y && y <= b.y);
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
}
