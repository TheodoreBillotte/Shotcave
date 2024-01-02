package fr.bytebroth.shotcave.manager;

import fr.bytebroth.shotcave.api.manager.IWeaponConfigManager;
import fr.bytebroth.shotcave.api.object.IDataContainer;
import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.api.object.weapons.IWeapon;
import fr.bytebroth.shotcave.object.weapon.MeleeWeapon;
import fr.bytebroth.shotcave.object.weapon.Weapon;
import fr.bytebroth.shotcave.object.weapon.projectile_gun.PotatoCannon;
import fr.bytebroth.shotcave.object.weapon.projectile_gun.ProjectileGun;
import fr.bytebroth.shotcave.object.weapon.projectile_gun.summoner_gun.DynamiteWeapon;
import fr.bytebroth.shotcave.object.weapon.projectile_gun.summoner_gun.SummonerGun;
import fr.bytebroth.shotcave.object.weapon.raycast_gun.InstrumentWeapon;
import fr.bytebroth.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.bytebroth.shotcave.object.weapon.raycast_gun.RicochetGun;
import fr.bytebroth.shotcave.object.weapon.raycast_gun.UnicornGun;
import fr.bytebroth.shotcave.tool.Configs;
import fr.bytebroth.shotcave.tool.DataContainer;
import fr.bytebroth.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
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
    public static IWeapon getWeaponStatic(IGameLivingEntity entity) {
        if (entity.getLivingEntity().getEquipment() == null)
            return null;
        return getWeaponStatic(entity.getLivingEntity().getEquipment().getItemInMainHand());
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
        LoggerUtil.info("loading weapons...");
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
        LoggerUtil.info("loaded " + weapons.size() + " weapons");
    }

    public static boolean isWeaponStatic(ItemStack itemStack) {
        DataContainer dataContainer = new DataContainer(itemStack);
        if (!dataContainer.containsString("type"))
            return false;
        return dataContainer.getString("type").equals("weapon");
    }

    @Nullable
    public static IDataContainer getWeaponDataStatic(IGameLivingEntity shooter) {
        if (shooter.getLivingEntity().getEquipment() == null)
            return null;

        ItemStack itemStack = shooter.getLivingEntity().getEquipment().getItemInMainHand();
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

    @Nullable
    @Override
    public IWeapon getWeapon(String id) {
        return getWeaponStatic(id);
    }

    @Nullable
    @Override
    public IWeapon getWeapon(IGameLivingEntity entity) {
        return getWeaponStatic(entity);
    }

    @Nullable
    @Override
    public IWeapon getWeapon(ItemStack itemStack) {
        return getWeaponStatic(itemStack);
    }

    @Nullable
    @Override
    public IDataContainer getWeaponData(IGameLivingEntity shooter) {
        return getWeaponDataStatic(shooter);
    }

    @Nullable
    @Override
    public IDataContainer getWeaponData(ItemStack itemStack) {
        return getWeaponDataStatic(itemStack);
    }
}
