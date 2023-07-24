package fr.theobosse.roguelike.generation;

import fr.theobosse.roguelike.objects.Enemy;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

import java.util.ArrayList;

public class NaturalSpawn {

    private final int mobSpawnChance;
    private final ArrayList<MobSpawn> mobs;
    private final Level level;
    private int totalChance = 0;

    public NaturalSpawn(Level level, ConfigurationSection section) {
        this.mobSpawnChance = section.getInt("mob-spawn-chance", 25);
        this.mobs = new ArrayList<>();
        this.level = level;

        if (!section.contains("mobs")) return;
        ConfigurationSection mobsSection = section.getConfigurationSection("mobs");
        if (mobsSection == null) return;

        for (String mobName : mobsSection.getKeys(false)) {
            Enemy enemy = Enemy.getEnemy(mobName);
            if (enemy == null) continue;
            int chance = mobsSection.getInt(mobName, 1);
            mobs.add(new MobSpawn(enemy, chance));
        }
        this.totalChance = mobs.stream().mapToInt(mob -> mob.chance).sum();
    }

    private Enemy getRandomMob() {
        int random = (int) (Math.random() * totalChance);
        for (MobSpawn mob : mobs) {
            random -= mob.chance;
            if (random <= 0) return mob.enemy;
        }
        throw new IllegalStateException("No mob found");
    }

    public Entity spawnMob(Location loc) {
        if (Math.random() * 100 > mobSpawnChance) return null;
        World world = loc.getWorld();
        if (world == null) return null;

        for (int y = 0; y < level.getRoomHeight(); y++)
            if (!(world.getBlockAt(loc.getBlockX(), loc.getBlockY() + y, loc.getBlockZ()).getType().isSolid() ||
                world.getBlockAt(loc.getBlockX(), loc.getBlockY() + y + 1, loc.getBlockZ()).getType().isSolid()))
                return getRandomMob().spawn(loc.clone().add(.5, y, .5));
        return null;
    }

    private record MobSpawn(Enemy enemy, int chance) {}

}
