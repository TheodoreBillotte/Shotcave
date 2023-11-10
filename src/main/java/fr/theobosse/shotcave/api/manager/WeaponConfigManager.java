package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.objects.weapons.MeleeWeapon;
import fr.theobosse.shotcave.objects.weapons.Weapon;
import fr.theobosse.shotcave.objects.weapons.projectile_gun.PotatoCannon;
import fr.theobosse.shotcave.objects.weapons.projectile_gun.ProjectileGun;
import fr.theobosse.shotcave.objects.weapons.projectile_gun.summoner_gun.DynamiteWeapon;
import fr.theobosse.shotcave.objects.weapons.projectile_gun.summoner_gun.SummonerGun;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RicochetGun;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.InstrumentWeapon;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.RaycastGun;
import fr.theobosse.shotcave.objects.weapons.raycast_gun.UnicornGun;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.HashMap;

public class WeaponConfigManager {

    public static final HashMap<String, Weapon> weapons = new HashMap<>();

    @Nullable
    public static Weapon getWeapon(String id) {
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
    public static Weapon getWeapon(LivingEntity entity) {
        if (entity.getEquipment() == null) return null;
        return getWeapon(entity.getEquipment().getItemInMainHand());
    }

    @Nullable
    public static Weapon getWeapon(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        if (!WeaponConfigManager.isWeapon(itemStack)) {
            return null;
        }
        DataContainer dataContainer = new DataContainer(itemStack);
        String id = dataContainer.getString("id");
        if (id == null) {
            return null;
        }
        return getWeapon(id);
    }

    public static void load() {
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
    }

    public static boolean isWeapon(ItemStack itemStack) {
        DataContainer dataContainer = new DataContainer(itemStack);
        if (!dataContainer.containsString("type"))
            return false;
        return dataContainer.getString("type").equals("weapon");
    }

    @Nullable
    public static DataContainer getWeaponData(LivingEntity shooter) {
        if (shooter.getEquipment() == null)
            return null;

        ItemStack itemStack = shooter.getEquipment().getItemInMainHand();
        return getWeaponData(itemStack);
    }

    @Nullable
    public static DataContainer getWeaponData(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isWeapon(itemStack))
            return null;

        return new DataContainer(itemStack);
    }
}
