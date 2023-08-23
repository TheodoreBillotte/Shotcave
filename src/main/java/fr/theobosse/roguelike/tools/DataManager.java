package fr.theobosse.roguelike.tools;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.objects.LootCrate;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import org.bukkit.NamespacedKey;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class DataManager {

    private TileState tile;
    private PersistentDataContainer container;
    private ItemStack is;
    private ItemMeta im;

    public DataManager(ItemStack is) {
        this.is = is;
        this.im = is.getItemMeta();

        if (im == null) return;
        this.container = im.getPersistentDataContainer();
    }

    public DataManager(TileState tile) {
        this.container = tile.getPersistentDataContainer();
        this.tile = tile;
    }

    public DataManager(Entity entity) {
        this.container = entity.getPersistentDataContainer();
    }

    public static NamespacedKey getKey(String data) {
        return new NamespacedKey(RogueLike.instance, data);
    }

    public <T, Z> void set(String data, PersistentDataType<T, Z> type, Z value) {
        if (container == null) return;
        container.set(new NamespacedKey(RogueLike.instance, data), type, value);
        if (is != null) is.setItemMeta(im);
        if (tile != null) tile.update();
    }

    public <T, Z> boolean contains(String data, PersistentDataType<T, Z> type) {
        if (container == null) return false;
        return container.has(new NamespacedKey(RogueLike.instance, data), type);
    }

    public <T, Z> Z get(String data, PersistentDataType<T, Z> type) {
        if (contains(data, type))
            return container.get(new NamespacedKey(RogueLike.instance, data), type);
        return null;
    }

    public void add(String data, double value) {
        if (contains(data, PersistentDataType.INTEGER))
            set(data, PersistentDataType.INTEGER, get(data, PersistentDataType.INTEGER) + (int) value);
        else if (contains(data, PersistentDataType.FLOAT))
            set(data, PersistentDataType.FLOAT, get(data, PersistentDataType.FLOAT) + (float) value);
        else if (contains(data, PersistentDataType.DOUBLE))
            set(data, PersistentDataType.DOUBLE, get(data, PersistentDataType.DOUBLE) + value);
    }

    public void sub(String data, double value) {
        add(data, -value);
    }

    public Weapon getWeapon() {
        return Weapon.getWeapon(get("id", PersistentDataType.STRING));
    }

    public Enemy getEnemy() {
        return Enemy.getEnemy(get("id", PersistentDataType.STRING));
    }

    public LootCrate getLootCrate() {
        return LootCrate.getLootCrate(get("id", PersistentDataType.STRING));
    }

    public int getInt(String data) {
        return get(data, PersistentDataType.INTEGER);
    }

    public double getDouble(String data) {
        return get(data, PersistentDataType.DOUBLE);
    }

    public float getFloat(String data) {
        return get(data, PersistentDataType.FLOAT);
    }

    public String getString(String data) {
        return get(data, PersistentDataType.STRING);
    }

    public boolean getBoolean(String data) {
        return get(data, PersistentDataType.BOOLEAN);
    }

    public void setInt(String data, int value) {
        set(data, PersistentDataType.INTEGER, value);
    }

    public void setDouble(String data, double value) {
        set(data, PersistentDataType.DOUBLE, value);
    }

    public void setFloat(String data, float value) {
        set(data, PersistentDataType.FLOAT, value);
    }

    public void setString(String data, String value) {
        set(data, PersistentDataType.STRING, value);
    }

    public void setBoolean(String data, boolean value) {
        set(data, PersistentDataType.BOOLEAN, value);
    }

    public boolean containsInt(String name) {
        return contains(name, PersistentDataType.INTEGER);
    }

    public boolean containsDouble(String name) {
        return contains(name, PersistentDataType.DOUBLE);
    }

    public boolean containsFloat(String name) {
        return contains(name, PersistentDataType.FLOAT);
    }

    public boolean containsString(String name) {
        return contains(name, PersistentDataType.STRING);
    }

    public boolean containsBoolean(String name) {
        return contains(name, PersistentDataType.BOOLEAN);
    }
}
