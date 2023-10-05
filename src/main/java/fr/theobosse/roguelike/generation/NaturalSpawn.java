package fr.theobosse.roguelike.generation;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.generation.generators.MazeInfo;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.tools.EntityUtil;
import jline.internal.Nullable;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.joml.Vector3i;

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

    private Enemy getRandomMob(Game game) {
        int random = game.getRandom().nextInt(totalChance);
        for (MobSpawn mob : mobs) {
            random -= mob.chance;
            if (random <= 0) return mob.enemy;
        }
        throw new IllegalStateException("No mob found");
    }

    public Entity spawnMob(@Nullable Game game, Location baseLoc, int floor, final DungeonGenerator.GenerationRoomType roomType) {
        if (game.getRandom().nextInt(100) > (mobSpawnChance * game.getPlayers().size() * (roomType == DungeonGenerator.GenerationRoomType.ROOM ? 1: 1.5)))
            return null;
        World world = baseLoc.getWorld();
        if (world == null) return null;

        Location loc = baseLoc.clone().add(.5, 0, .5);
        int floorHeight = level.getRoomHeight() / level.getFloors();
        Enemy enemy = getRandomMob(game);
        for (int y = 0; y < floorHeight - 2; y++) {
            int yPos = baseLoc.getBlockY() + (floor * floorHeight) + y;
            loc.setY(yPos);
            if (EntityUtil.canSpawn(enemy.getEntityType(), loc)) {
                return enemy.spawn(loc, game, roomType.equals(DungeonGenerator.GenerationRoomType.ROOM));
            }
        }
        return null;
    }

    public void spawnMobs(Game game, MazeInfo generation, Location loc) {
        Location spawnLoc = loc.clone().add(generation.offset());

        Bukkit.getScheduler().runTaskAsynchronously(RogueLike.instance, () -> {
            DungeonGenerator.GenerationRoomType roomType;
            Vector3i start = generation.entrance();
            int protection = game.getStructure().getMobSpawnProtection();
            int sx = start.x / level.getRoomSize();
            int sz = start.z / level.getRoomSize();

            for (int ix = 0; ix < generation.maze().length; ix++) {
                for (int iz = 0; iz < generation.maze().length; iz++) {
                    if (ix >= sx - protection && ix <= sx + protection && iz >= sz - protection && iz <= sz + protection)
                        continue;
                    roomType = generation.maze()[ix][iz];
                    if (!(roomType == DungeonGenerator.GenerationRoomType.ROOM || roomType == DungeonGenerator.GenerationRoomType.BRANCH || roomType == DungeonGenerator.GenerationRoomType.TREASURE))
                        continue;

                    for (int x = 0; x < level.getRoomSize(); x++) {
                        for (int z = 0; z < level.getRoomSize(); z++) {

                            Location blockLoc = spawnLoc.clone().add(ix * level.getRoomSize() + x, 0, iz * level.getRoomSize() + z);
                            final DungeonGenerator.GenerationRoomType finalRoomType = roomType;
                            Bukkit.getScheduler().runTask(RogueLike.instance, () -> {
                                for (int floor = 0; floor < level.getFloors(); floor++)
                                    spawnMob(game, blockLoc, floor, finalRoomType);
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
