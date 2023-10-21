package fr.theobosse.shotcave.api.objects;

import fr.theobosse.shotcave.configs.MobConfig;
import fr.theobosse.shotcave.objects.lootcrates.LootCrate;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import org.bukkit.persistence.PersistentDataType;

public interface IDataContainer {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    <T, Z> Z get(String data, PersistentDataType<T, Z> type);

    int getInt(String data);
    double getDouble(String data);
    float getFloat(String data);
    String getString(String data);
    boolean getBoolean(String data);

    Weapon getWeapon();
    MobConfig getEnemy();
    LootCrate getLootCrate();


      /////////////////////
     //     SETTERS     //
    /////////////////////

    <T, Z> void set(String data, PersistentDataType<T, Z> type, Z value);

    void setInt(String data, int value);
    void setDouble(String data, double value);
    void setFloat(String data, float value);
    void setString(String data, String value);
    void setBoolean(String data, boolean value);


      /////////////////////
     //     METHODS     //
    /////////////////////

    void add(String data, double value);
    void sub(String data, double value);

    <T, Z> boolean contains(String data, PersistentDataType<T, Z> type);
    boolean containsInt(String data);
    boolean containsDouble(String data);
    boolean containsFloat(String data);
    boolean containsString(String data);
    boolean containsBoolean(String data);

}
