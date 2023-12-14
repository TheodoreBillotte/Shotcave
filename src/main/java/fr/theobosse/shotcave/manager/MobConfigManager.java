package fr.theobosse.shotcave.manager;

import fr.theobosse.shotcave.api.manager.IMobConfigManager;
import fr.theobosse.shotcave.api.object.IDataContainer;
import fr.theobosse.shotcave.api.object.entity.IMobConfig;
import fr.theobosse.shotcave.config.MobConfig;
import fr.theobosse.shotcave.game.util.PlayerMobConfig;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.DataContainer;
import fr.theobosse.shotcave.tool.LoggerUtil;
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

    public static IMobConfig getConfigEntityStatic(String id) {
        if (!mobConfigs.containsKey(id))
            return null;
        return mobConfigs.get(id);
    }

    @Nullable
    public static IMobConfig getConfigEntityStatic(Entity entity) {
        if (entity == null)
            return null;
        DataContainer dataContainer = new DataContainer(entity);
        if (entity instanceof Player)
            return new PlayerMobConfig((Player) entity);

        if (!(dataContainer.containsString("type") && dataContainer.getString("type").equals("enemy"))) {
            return null;
        }
        return getConfigEntityStatic(dataContainer.getString("id"));
    }

    public static ArrayList<IMobConfig> getMobConfigsStatic() {
        return new ArrayList<>(mobConfigs.values());
    }

    public static void load() {
        LoggerUtil.info("Enemy.load: loading entities...");
        YamlConfiguration config = Configs.getConfig("entities");
        if (config == null) {
            LoggerUtil.warning("Enemy.load: entitiesentities.yml not found");
            return;
        }
        mobConfigs.clear();
        for (String id : config.getKeys(false)) {
            ConfigurationSection enemyConfig = Objects.requireNonNull(config.getConfigurationSection(id));
            MobConfig enemy = new MobConfig(enemyConfig);
            mobConfigs.put(id, enemy);
        }
        LoggerUtil.info("Enemy.load: loaded " + mobConfigs.size() + " entities");
    }

    public static IDataContainer getDataStatic(Entity entity) {
        return new DataContainer(entity);
    }

    @Nullable
    @Override
    public IMobConfig getConfigEntity(Entity entity) {
        return getConfigEntityStatic(entity);
    }

    @Nullable
    @Override
    public IMobConfig getConfigEntity(String id) {
        return getConfigEntityStatic(id);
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
