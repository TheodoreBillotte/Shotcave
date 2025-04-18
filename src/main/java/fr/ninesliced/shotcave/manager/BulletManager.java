package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.api.object.weapons.IBullet;
import fr.ninesliced.shotcave.object.weapon.bullet.BulletConfig;
import fr.ninesliced.shotcave.object.weapon.bullet.ProjectileBullet;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.*;

public class BulletManager {
    private static BulletManager instance;

    private final HashMap<String, BulletConfig> bulletConfigs;
    private final HashSet<IBullet> bulletInstances;
    private final HashMap<UUID, IBullet> projectileBulletInstances;

    public static BulletManager getInstance() {
        if (instance == null) {
            instance = new BulletManager();
        }
        return instance;
    }

    private BulletManager() {
        this.bulletConfigs = new HashMap<>();
        this.bulletInstances = new HashSet<>();
        this.projectileBulletInstances = new HashMap<>();

        Bukkit.getScheduler().runTaskTimer(Shotcave.instance, this::moveBullets, 0, 1);
    }

    public void load() {
        LoggerUtil.info("loading bullets...");
        YamlConfiguration config = Configs.getConfig("bullets");

        if (config == null) {
            LoggerUtil.warning("BulletManager.load: no bullets.yml file found. Aborting loading of bullets.");
            return;
        }

        bulletConfigs.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection configSection = config.getConfigurationSection(id);
            if (configSection == null)
                continue;

            BulletConfig bullet = new BulletConfig(configSection);
            bulletConfigs.put(id, bullet);
        }
        LoggerUtil.info("loaded " + bulletConfigs.size() + " bullets");
    }

    public List<IModuleContainer> getBulletConfigs() {
        return List.copyOf(bulletConfigs.values());
    }

    public BulletConfig getBullet(String name) {
        return bulletConfigs.get(name);
    }

    public boolean isBullet(String name) {
        return bulletConfigs.containsKey(name);
    }

    public void registerBullet(IBullet bullet) {
        bulletInstances.add(bullet);

        if (bullet instanceof ProjectileBullet projectileBullet) {
            projectileBulletInstances.put(projectileBullet.getProjectile().getUniqueId(), projectileBullet);
        }
    }

    public Set<IBullet> getBulletInstances() {
        return bulletInstances;
    }

    public IBullet getBullet(UUID uuid) {
        return projectileBulletInstances.get(uuid);
    }

    public void moveBullets() {
        bulletInstances.removeIf(bullet -> !bullet.move());
    }

    public void removeBullet(IBullet bullet) {
        if (bullet instanceof ProjectileBullet projectileBullet) {
            projectileBulletInstances.remove(projectileBullet.getProjectile().getUniqueId());
            projectileBullet.getProjectile().remove();
        }

        bulletInstances.remove(bullet);
    }
}
