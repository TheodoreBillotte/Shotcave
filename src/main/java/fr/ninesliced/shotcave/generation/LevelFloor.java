package fr.ninesliced.shotcave.generation;

import fr.ninesliced.shotcave.api.generation.ILevelFloor;
import fr.ninesliced.shotcave.api.generation.MobSpawn;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.manager.MobConfigManager;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;

public class LevelFloor implements ILevelFloor {
    private final int mobSpawnChance;
    private final ArrayList<MobSpawn> mobs;
    private int totalChance = 0;

    public LevelFloor(ConfigurationSection section) {
        this.mobSpawnChance = section.getInt("mob-spawn-chance", 25);
        this.mobs = new ArrayList<>();

        if (!section.contains("mobs")) return;
        ConfigurationSection mobsSection = section.getConfigurationSection("mobs");
        if (mobsSection == null) return;

        for (String mobName : mobsSection.getKeys(false)) {
            IMobConfig enemy = MobConfigManager.getInstance().getMobConfig(mobName);
            if (enemy == null) continue;
            int chance = mobsSection.getInt(mobName, 1);
            mobs.add(new MobSpawn(enemy, chance));
        }
        this.totalChance = mobs.stream().mapToInt(MobSpawn::chance).sum();
    }

    public ArrayList<MobSpawn> getMobs() {
        return mobs;
    }

    public int getTotalChance() {
        return totalChance;
    }

    public int getMobSpawnChance() {
        return mobSpawnChance;
    }
}
