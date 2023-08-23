package fr.theobosse.roguelike.generation;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
        return spawnMob(null, loc);
    }

    public Entity spawnMob(Game game, Location loc) {
        if (new Random().nextInt(100) > mobSpawnChance * game.getPlayers().size()) return null;
        World world = loc.getWorld();
        if (world == null) return null;

        for (int y = 0; y < level.getRoomHeight() - 2; y++)
            if (!(world.getBlockAt(loc.getBlockX(), loc.getBlockY() + y, loc.getBlockZ()).getType().isSolid() ||
                    world.getBlockAt(loc.getBlockX(), loc.getBlockY() + y + 1, loc.getBlockZ()).getType().isSolid()) &&
                    world.getBlockAt(loc.getBlockX(), loc.getBlockY() + y - 1, loc.getBlockZ()).getType().isSolid())
                return getRandomMob().spawn(loc.clone().add(.5, y, .5), game);
        return null;
    }

    public void spawnMobs(Game game, Level level, DungeonGenerator.GenerationInfo generation, Location loc, List<Entity> mobs) {
        Location spawnLoc = loc.clone();

        Bukkit.getScheduler().runTaskAsynchronously(RogueLike.instance, () -> {
            DungeonGenerator.GenerationRoomType roomType;
            DungeonGenerator.GenerationInfo info = game.getGenerationInfos().get(game.getCurrentLevel());
            Vector3i start = info.startPos();
            int protection = game.getStructure().getMobSpawnProtection();

            for (int ix = 0; ix < generation.maze().length; ix++) {
                for (int iz = 0; iz < generation.maze().length; iz++) {
                    if (ix >= start.x - protection && ix <= start.x + protection && iz >= start.z - protection && iz <= start.z + protection)
                        continue;
                    roomType = generation.maze()[ix][iz];
                    if (!(roomType == DungeonGenerator.GenerationRoomType.ROOM || roomType == DungeonGenerator.GenerationRoomType.BRANCH))
                        continue;

                    for (int x = 0; x < level.getRoomSize(); x++) {
                        for (int z = 0; z < level.getRoomSize(); z++) {

                            Location blockLoc = spawnLoc.clone().add(ix * level.getRoomSize() + x, 0, iz * level.getRoomSize() + z);
                            Bukkit.getScheduler().runTask(RogueLike.instance, () -> {
                                Entity mob = spawnMob(game, blockLoc);
                                if (mob != null)
                                    mobs.add(mob);
                            });
                        }
                    }
                }
            }
        });
    }

    private record MobSpawn(Enemy enemy, int chance) {
    }

}
