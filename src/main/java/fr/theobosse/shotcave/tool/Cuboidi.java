package fr.theobosse.shotcave.tool;

import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.util.function.Consumer;

/**
 * 3D equivalent for {@link Recti}. Represents a 3D box with its {@code a} point inclusive and {@code b} point exclusive.
 */
public class Cuboidi {
    private Vector3i a;
    private Vector3i b;

    public Cuboidi(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.a = new Vector3i();
        this.b = new Vector3i();
        this.a.x = Math.min(x1, x2);
        this.a.y = Math.min(y1, y2);
        this.a.z = Math.min(z1, z2);
        this.b.x = Math.max(x1, x2);
        this.b.y = Math.max(y1, y2);
        this.b.z = Math.max(z1, z2);
    }

    public Cuboidi(Vector3i a, Vector3i b) {
        this(a.x, a.y, a.z, b.x, b.y, b.z);
    }


    public Vector3i getA() {
        return a;
    }
    public Vector3i getB() {
        return b;
    }
    public Vector3i a() {
        return a;
    }
    public Vector3i b() {
        return b;
    }
    public Vector3i position() {
        return new Vector3i(a.x, a.y, a.z);
    }


    public int sizeX() {
        return this.b.x - this.a.x;
    }
    public int sizeY() {
        return this.b.y - this.a.y;
    }
    public int sizeZ() {
        return this.b.z - this.a.z;
    }
    public Vector3i size() {
        return new Vector3i(sizeX(), sizeY(), sizeZ());
    }
    public void setSize(Vector3i size) {
        this.b.x = this.a.x + size.x();
        this.b.y = this.b.y + size.y();
        this.b.z = this.b.z + size.z();
    }


    public int volume() {
        return sizeX() * sizeY() * sizeZ();
    }

    public boolean contains(int x, int y, int z) {
        return (a.x <= x && x < b.x) && (a.y <= y && y < b.y) && (a.z <= z && z < b.z);
    }


    public void iterate(Consumer<Vector3i> func) {
        for (int ix = a.x(); ix < b.x(); ix++) {
            for (int iy = a.y(); iy < b.y(); iy++) {
                for (int iz = a.z(); iz < b.z(); iz++) {
                    func.accept(new Vector3i(ix, iy, iz));
                }
            }
        }
    }
}
