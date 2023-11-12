package fr.theobosse.shotcave.api.manager;

import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.config.MobConfig;
import fr.theobosse.shotcave.game.utils.PlayerMobConfig;
import fr.theobosse.shotcave.tools.Configs;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class MobConfigManager {
    private static final HashMap<String, MobConfig> mobConfigs = new HashMap<>();

    public static MobConfig getConfigEntity(String id) {
        if (!mobConfigs.containsKey(id))
            return null;
        return mobConfigs.get(id);
    }

    @Nullable
    public static IMobConfig getConfigEntity(Entity entity) {
        if (entity == null)
            return null;
        DataContainer dataContainer = new DataContainer(entity);
        if (entity instanceof Player)
            return new PlayerMobConfig((Player) entity);

        if (!(dataContainer.containsString("type") && dataContainer.getString("type").equals("enemy"))) {
            return null;
        }
        return getConfigEntity(dataContainer.getString("id"));
    }

    public static ArrayList<MobConfig> getMobConfigs() {
        return new ArrayList<>(mobConfigs.values());
    }

    public static void load() {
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
    }

    public static DataContainer getData(Entity entity) {
        return new DataContainer(entity);
    }
}
