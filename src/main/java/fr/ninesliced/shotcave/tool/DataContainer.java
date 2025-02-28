package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import org.bukkit.NamespacedKey;
import org.bukkit.block.TileState;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class DataContainer implements IDataContainer {

    private TileState tile;
    private PersistentDataContainer container;
    private ItemStack is;
    private ItemMeta im;

    public DataContainer(ItemStack is) {
        this.is = is;
        this.im = is.getItemMeta();

        if (im == null) return;
        this.container = im.getPersistentDataContainer();
    }

    public DataContainer(TileState tile) {
        this.container = tile.getPersistentDataContainer();
        this.tile = tile;
    }

    public DataContainer(Entity entity) {
        this.container = entity.getPersistentDataContainer();
    }
    public DataContainer(PersistentDataContainer dataContainer) {
        this.container = dataContainer;
    }

    public static NamespacedKey getKey(String data) {
        return new NamespacedKey(Shotcave.instance, data);
    }

    public <T, Z> void set(String data, PersistentDataType<T, Z> type, Z value) {
        if (container == null) return;
        container.set(new NamespacedKey(Shotcave.instance, data), type, value);
        if (is != null) is.setItemMeta(im);
        if (tile != null) tile.update();
    }

    public <T, Z> boolean contains(String data, PersistentDataType<T, Z> type) {
        if (container == null) return false;
        return container.has(new NamespacedKey(Shotcave.instance, data), type);
    }

    public <T, Z> Z get(String data, PersistentDataType<T, Z> type) {
        if (contains(data, type))
            return container.get(new NamespacedKey(Shotcave.instance, data), type);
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

    public void appendString(String data, String value) {
        if (!containsStringArray(data))
            return;

        ArrayList<String> strings = new ArrayList<>(Arrays.asList(getStringArray(data))); // why must we suffer like this
        strings.add(value);
        setStringArray(data, strings);
    }
    public void removeString(String data, String value) {
        if (!containsStringArray(data))
            return;

        ArrayList<String> strings = new ArrayList<>(Arrays.asList(getStringArray(data)));
        strings.remove(value);
        setStringArray(data, strings);
    }

    public void sub(String data, double value) {
        add(data, -value);
    }

    // GET

    public int getInt(String data) {
        return get(data, PersistentDataType.INTEGER);
    }

    public double getDouble(String data) {
        return get(data, PersistentDataType.DOUBLE);
    }

    public long getLong(String data) {
        return get(data, PersistentDataType.LONG);
    }

    public float getFloat(String data) {
        return get(data, PersistentDataType.FLOAT);
    }

    public String getString(String data) {
        return get(data, PersistentDataType.STRING);
    }

    public String[] getStringArray(String data) {
        String string = get(data, PersistentDataType.STRING);
        if (string.isEmpty())
            return new String[]{};
        return string.split("\\$");
    }

    public DataContainer getDataContainer(String data) {
        return new DataContainer(get(data, PersistentDataType.TAG_CONTAINER));
    }

    public List<IDataContainer> getDataContainerArray(String data) {
        PersistentDataContainer[] persistentDataContainers = get(data, PersistentDataType.TAG_CONTAINER_ARRAY);
        return Arrays.stream(persistentDataContainers).map(
                persistentDataContainer -> (IDataContainer) new DataContainer(persistentDataContainer)
        ).toList();
    }

    @Override
    public boolean getBoolean(String data) {
        return containsBoolean(data) && get(data, PersistentDataType.BOOLEAN);
    }

    public int getInt(String data, int defaultValue) {
        if (!containsInt(data))
            return defaultValue;
        return get(data, PersistentDataType.INTEGER);
    }

    public double getDouble(String data, double defaultValue) {
        if (!containsDouble(data))
            return defaultValue;
        return get(data, PersistentDataType.DOUBLE);
    }

    public long getLong(String data, long defaultValue) {
        if (!containsLong(data))
            return defaultValue;
        return get(data, PersistentDataType.LONG);
    }

    public float getFloat(String data, float defaultValue) {
        if (!containsFloat(data))
            return defaultValue;
        return get(data, PersistentDataType.FLOAT);
    }

    public String getString(String data, String defaultValue) {
        if (!containsString(data))
            return defaultValue;
        return get(data, PersistentDataType.STRING);
    }

    public String[] getStringArray(String data, String[] defaultValue) {
        if (!containsStringArray(data))
            return defaultValue;
        return getStringArray(data);
    }

    public DataContainer getDataContainer(String data, DataContainer defaultValue) {
        if (!containsDataContainer(data))
            return defaultValue;
        return getDataContainer(data);
    }

    public List<IDataContainer> getDataContainerArray(String data, List<IDataContainer> defaultValue) {
        if (!containsDataContainerArray(data))
            return defaultValue;
        return getDataContainerArray(data);
    }

    public boolean getBoolean(String data, boolean defaultValue) {
        if (!containsBoolean(data))
            return defaultValue;
        return getBoolean(data);
    }

    ////////////
    public boolean isInStringArray(String data, String value) {
        String[] strings = getStringArray(data);
        if (!containsStringArray(data))
            return false;
        if (Arrays.asList(strings).contains(value)) {
            return true;
        }
        return false;
    }

    // SET
    public void setInt(String data, int value) {
        set(data, PersistentDataType.INTEGER, value);
    }

    public void setDouble(String data, double value) {
        set(data, PersistentDataType.DOUBLE, value);
    }

    public void setFloat(String data, float value) {
        set(data, PersistentDataType.FLOAT, value);
    }

    public void setLong(String data, long value) {
        set(data, PersistentDataType.LONG, value);
    }

    public void setString(String data, String value) {
        set(data, PersistentDataType.STRING, value);
    }

    public void setStringArray(String data, Collection<String> values) {
        set(data, PersistentDataType.STRING, String.join("$", values));
    }

    public void setBoolean(String data, boolean value) {
        set(data, PersistentDataType.BOOLEAN, value);
    }

    public void setDataContainer(String data, IDataContainer value) {
        set(data, PersistentDataType.TAG_CONTAINER, value.getContainer());
    }

    public void setDataContainerArray(String data, Collection<IDataContainer> values) {
        // "This is so much verbose that is hurts me inside." – Natix, from StackOverflow
        PersistentDataContainer[] persistentDataContainers = (PersistentDataContainer[]) values.stream().map(IDataContainer::getContainer).toArray();
        set(data, PersistentDataType.TAG_CONTAINER_ARRAY, persistentDataContainers);
    }

    // CONTAINS

    public boolean containsInt(String name) {
        return contains(name, PersistentDataType.INTEGER);
    }

    public boolean containsDouble(String name) {
        return contains(name, PersistentDataType.DOUBLE);
    }

    public boolean containsFloat(String name) {
        return contains(name, PersistentDataType.FLOAT);
    }

    public boolean containsLong(String name) {
        return contains(name, PersistentDataType.LONG);
    }

    public boolean containsString(String name) {
        return contains(name, PersistentDataType.STRING);
    }

    public boolean containsStringArray(String name) {
        return contains(name, PersistentDataType.STRING);
    }

    public boolean containsBoolean(String name) {
        return contains(name, PersistentDataType.BOOLEAN);
    }

    public boolean containsDataContainer(String name) {
        return contains(name, PersistentDataType.TAG_CONTAINER);
    }

    public boolean containsDataContainerArray(String name) {
        return contains(name, PersistentDataType.TAG_CONTAINER_ARRAY);
    }

    ////

    public PersistentDataContainer getContainer() {
        return container;
    }
}
