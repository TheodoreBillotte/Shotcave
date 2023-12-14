package fr.theobosse.shotcave.manager;

import fr.theobosse.shotcave.api.manager.IWeaponConfigManager;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.weapons.IWeapon;
import fr.theobosse.shotcave.object.weapon.MeleeWeapon;
import fr.theobosse.shotcave.object.weapon.Weapon;
import fr.theobosse.shotcave.object.weapon.projectile_gun.PotatoCannon;
import fr.theobosse.shotcave.object.weapon.projectile_gun.ProjectileGun;
import fr.theobosse.shotcave.object.weapon.projectile_gun.summoner_gun.DynamiteWeapon;
import fr.theobosse.shotcave.object.weapon.projectile_gun.summoner_gun.SummonerGun;
import fr.theobosse.shotcave.object.weapon.raycast_gun.InstrumentWeapon;
import fr.theobosse.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.object.weapon.raycast_gun.RicochetGun;
import fr.theobosse.shotcave.object.weapon.raycast_gun.UnicornGun;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.HashMap;

public class WeaponConfigManager implements IWeaponConfigManager {

    public static final HashMap<String, Weapon> weapons = new HashMap<>();

    @Nullable
    public static IWeapon getWeaponStatic(String id) {
        if (id == null) {
            LoggerUtil.warning("Weapon.getWeapon: attempt to get weapon with id null, returning null");
            return null;
        }
        if (!weapons.containsKey(id)) {
            LoggerUtil.warning("Weapon.getWeapon: cannot find weapon with id '" + id + "', returning null");
            return null;
        }

        return weapons.get(id);
    }

    @Nullable
    public static IWeapon getWeaponStatic(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getWeaponStatic(entity.getEquipment().getItemInMainHand());
    }

    @Nullable
    public static IWeapon getWeaponStatic(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        if (!WeaponConfigManager.isWeaponStatic(itemStack)) {
            return null;
        }
        DataContainer dataContainer = new DataContainer(itemStack);
        String id = dataContainer.getString("id");
        if (id == null) {
            return null;
        }
        return getWeaponStatic(id);
    }

    public static void load() {
        LoggerUtil.info("WeaponConfigManager.load: loading weapons...");
        YamlConfiguration config = Configs.getConfig("weapons");
        if (config == null) {
            LoggerUtil.warning("WeaponConfigManager.load: no weapons.yml file found. Aborting loading of weapons.");
            return;
        }
        weapons.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            Weapon weapon;
            if (configSection == null)
                continue;

            String categoryString = configSection.getString("category", "");
            weapon = switch (categoryString) {
                case "raycast" -> new RaycastGun(configSection);
                case "projectile" -> new ProjectileGun(configSection);
                case "summoner" -> new SummonerGun(configSection);
                case "melee" -> new MeleeWeapon(configSection);
                case "instrument" -> new InstrumentWeapon(configSection);
                case "potato-cannon" -> new PotatoCannon(configSection);
                case "dynamite" -> new DynamiteWeapon(configSection);
                case "ricochet" -> new RicochetGun(configSection);
                case "unicorn" -> new UnicornGun(configSection);
                default -> {
                    LoggerUtil.warning("WeaponConfigManager.load: invalid category provided for '" + id + "' weapon: '" + categoryString + "'");
                    yield new MeleeWeapon(configSection);
                }
            };
            weapons.put(id, weapon);
        }
        LoggerUtil.info("WeaponConfigManager.load: loaded " + weapons.size() + " weapons");
    }

    public static boolean isWeaponStatic(ItemStack itemStack) {
        DataContainer dataContainer = new DataContainer(itemStack);
        if (!dataContainer.containsString("type"))
            return false;
        return dataContainer.getString("type").equals("weapon");
    }

    @Nullable
    public static IDataContainer getWeaponDataStatic(LivingEntity shooter) {
        if (shooter.getEquipment() == null)
            return null;

        ItemStack itemStack = shooter.getEquipment().getItemInMainHand();
        return getWeaponDataStatic(itemStack);
    }

    @Nullable
    public static IDataContainer getWeaponDataStatic(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isWeaponStatic(itemStack))
            return null;

        return new DataContainer(itemStack);
    }

    @Override
    public boolean isWeapon(ItemStack itemStack) {
        return isWeaponStatic(itemStack);
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public IWeapon getWeapon(String id) {
        return getWeaponStatic(id);
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public IWeapon getWeapon(LivingEntity entity) {
        return getWeaponStatic(entity);
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public IWeapon getWeapon(ItemStack itemStack) {
        return getWeaponStatic(itemStack);
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public IDataContainer getWeaponData(LivingEntity shooter) {
        return getWeaponDataStatic(shooter);
    }

    @org.jetbrains.annotations.Nullable
    @Override
    public IDataContainer getWeaponData(ItemStack itemStack) {
        return getWeaponDataStatic(itemStack);
    }
}
