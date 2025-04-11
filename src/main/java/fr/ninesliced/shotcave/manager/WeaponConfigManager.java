package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.IWeaponConfigManager;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import fr.ninesliced.shotcave.object.weapon.MeleeWeapon;
import fr.ninesliced.shotcave.object.weapon.Weapon;
import fr.ninesliced.shotcave.object.weapon.projectile_gun.PotatoCannon;
import fr.ninesliced.shotcave.object.weapon.projectile_gun.ProjectileGun;
import fr.ninesliced.shotcave.object.weapon.projectile_gun.summoner_gun.DynamiteWeapon;
import fr.ninesliced.shotcave.object.weapon.projectile_gun.summoner_gun.SummonerGun;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.InstrumentWeapon;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.RaycastGun;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.RicochetGun;
import fr.ninesliced.shotcave.object.weapon.raycast_gun.UnicornGun;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;

public class WeaponConfigManager implements IWeaponConfigManager {
    private static WeaponConfigManager instance;

    public static WeaponConfigManager getInstance() {
        if (instance == null)
            instance = new WeaponConfigManager();
        return instance;
    }

    public final HashMap<String, Weapon> weapons = new HashMap<>();

    @Nullable
    public IWeapon getWeapon(String id) {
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
    public IWeapon getWeapon(IGameLivingEntity entity) {
        if (entity.getLivingEntity().getEquipment() == null)
            return null;
        return getWeapon(entity.getLivingEntity().getEquipment().getItemInMainHand());
    }

    public List<IWeapon> getWeapons() {
        return List.copyOf(weapons.values());
    }

    public <T extends IWeapon> List<T> getWeapons(Class<T> clazz) {
        return weapons.values().stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .toList();
    }

    @Nullable
    public IWeapon getWeapon(ItemStack itemStack) {
        if (itemStack == null || !isWeapon(itemStack))
            return null;

        DataContainer dataContainer = new DataContainer(itemStack);
        String id = dataContainer.getString("id");
        if (id == null) {
            return null;
        }
        return getWeapon(id);
    }

    public void load() {
        LoggerUtil.info("loading weapons...");
        YamlConfiguration config = Configs.getConfig("weapons");
        if (config == null) {
            LoggerUtil.warning("WeaponConfigManager.load: no weapons.yml file found. Aborting loading of weapons.");
            return;
        }
        weapons.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            if (configSection == null)
                continue;

            String categoryString = configSection.getString("category", "");
            Weapon weapon = switch (categoryString) {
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

    public boolean isWeapon(ItemStack itemStack) {
        DataContainer dataContainer = new DataContainer(itemStack);
        if (!dataContainer.containsString("type"))
            return false;
        return dataContainer.getString("type").equals("weapon");
    }

    @Nullable
    public IDataContainer getWeaponData(IGameLivingEntity shooter) {
        if (shooter.getLivingEntity().getEquipment() == null)
            return null;

        ItemStack itemStack = shooter.getLivingEntity().getEquipment().getItemInMainHand();
        return getWeaponData(itemStack);
    }

    @Nullable
    public IDataContainer getWeaponData(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null || !isWeapon(itemStack))
            return null;

        return new DataContainer(itemStack);
    }
}
