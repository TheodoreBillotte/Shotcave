package fr.ninesliced.shotcave.manager;

import fr.ninesliced.shotcave.api.manager.IMobConfigManager;
import fr.ninesliced.shotcave.api.object.IDataContainer;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.config.MobConfig;
import fr.ninesliced.shotcave.game.util.PlayerMobConfig;
import fr.ninesliced.shotcave.tool.Configs;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class MobConfigManager implements IMobConfigManager {
    private static final HashMap<String, MobConfig> mobConfigs = new HashMap<>();

    public static IMobConfig getMobConfigStatic(String id) {
        if (!mobConfigs.containsKey(id))
            return null;
        return mobConfigs.get(id);
    }

    @Nullable
    public static IMobConfig getMobConfigStatic(Entity entity) {
        if (entity == null)
            return null;
        DataContainer dataContainer = new DataContainer(entity);
        if (entity instanceof Player player)
            return new PlayerMobConfig(player, GameManager.getGamePlayerStatic(player));

        if (!(dataContainer.containsString("type") && dataContainer.getString("type").equals("enemy"))) {
            return null;
        }
        return getMobConfigStatic(dataContainer.getString("id"));
    }

    public static ArrayList<IMobConfig> getMobConfigsStatic() {
        return new ArrayList<>(mobConfigs.values());
    }

    public static void load() {
        LoggerUtil.info("loading entities...");
        YamlConfiguration config = Configs.getConfig("entities");
        if (config == null) {
            LoggerUtil.warning("Enemy.load: entitiesentities.yml not found");
            return;
        }
        mobConfigs.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection enemyConfig = Objects.requireNonNull(config.getConfigurationSection(id));
            try {
                MobConfig enemy = new MobConfig(enemyConfig);
                mobConfigs.put(id, enemy);
            } catch (Exception e) {
                LoggerUtil.warning("Enemy.load: error while loading enemy " + id);
                LoggerUtil.warning(e.getMessage());
            }
        }
        LoggerUtil.info("loaded " + mobConfigs.size() + " entities");
    }

    public static IDataContainer getDataStatic(Entity entity) {
        return new DataContainer(entity);
    }

    @Nullable
    @Override
    public IMobConfig getConfigEntity(Entity entity) {
        return getMobConfigStatic(entity);
    }

    @Nullable
    @Override
    public IMobConfig getConfigEntity(String id) {
        return getMobConfigStatic(id);
    }

    @Override
    public ArrayList<IMobConfig> getMobConfigs() {
        return getMobConfigsStatic();
    }

    @Override
    public IDataContainer getData(Entity entity) {
        return getDataStatic(entity);
    }
}
