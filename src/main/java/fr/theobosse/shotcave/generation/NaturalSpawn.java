package fr.theobosse.shotcave.generation;

import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.objects.entities.IGameEntity;
import fr.theobosse.shotcave.api.objects.entities.IMobConfig;
import fr.theobosse.shotcave.api.game.IGame;
import fr.theobosse.shotcave.api.generation.INaturalSpawn;
import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.generation.MobSpawn;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import fr.theobosse.shotcave.api.manager.MobConfigManager;
import fr.theobosse.shotcave.config.MobConfig;
import fr.theobosse.shotcave.tools.EntityUtil;
import jline.internal.Nullable;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.joml.Vector3i;

import java.util.ArrayList;

public class NaturalSpawn implements INaturalSpawn {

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
            MobConfig enemy = MobConfigManager.getConfigEntity(mobName);
            if (enemy == null) continue;
            int chance = mobsSection.getInt(mobName, 1);
            mobs.add(new MobSpawn(enemy, chance));
        }
        this.totalChance = mobs.stream().mapToInt(MobSpawn::chance).sum();
    }

    private IMobConfig getRandomMob(IGame game) {
        int random = game.getRandom().nextInt(totalChance);
        for (MobSpawn mob : mobs) {
            random -= mob.chance();
            if (random <= 0) return mob.enemy();
        }
        throw new IllegalStateException("No mob found");
    }

    public IGameEntity spawnMob(@Nullable IGame game, Location baseLoc, int floor, final GenerationRoomType roomType) {
        if (game.getRandom().nextInt(100) > (mobSpawnChance * game.getPlayers().size() * (roomType == GenerationRoomType.ROOM ? 1: 1.5)))
            return null;
        World world = baseLoc.getWorld();
        if (world == null) return null;

        Location loc = baseLoc.clone().add(.5, 0, .5);
        int floorHeight = level.getRoomHeight() / level.getFloors();
        IMobConfig enemy = getRandomMob(game);
        for (int y = 0; y < floorHeight - 2; y++) {
            int yPos = baseLoc.getBlockY() + (floor * floorHeight) + y;
            loc.setY(yPos);
            if (EntityUtil.canSpawn(enemy.getEntityType(), loc)) {
                return enemy.spawn(loc, game, roomType.equals(GenerationRoomType.ROOM));
            }
        }
        return null;
    }

    public void spawnMobs(IGame game, MazeInfo generation, Location loc) {
        Location spawnLoc = loc.clone().add(generation.offset());

        Bukkit.getScheduler().runTaskAsynchronously(Shotcave.instance, () -> {
            GenerationRoomType roomType;
            Vector3i start = generation.entrance();
            int protection = game.getStructure().getMobSpawnProtection();
            int sx = start.x / level.getRoomSize();
            int sz = start.z / level.getRoomSize();

            for (int ix = 0; ix < generation.maze().length; ix++) {
                for (int iz = 0; iz < generation.maze().length; iz++) {
                    if (ix >= sx - protection && ix <= sx + protection && iz >= sz - protection && iz <= sz + protection)
                        continue;
                    roomType = generation.maze()[ix][iz];
                    if (!(roomType == GenerationRoomType.ROOM || roomType == GenerationRoomType.BRANCH || roomType == GenerationRoomType.TREASURE))
                        continue;

                    for (int x = 0; x < level.getRoomSize(); x++) {
                        for (int z = 0; z < level.getRoomSize(); z++) {

                            Location blockLoc = spawnLoc.clone().add(ix * level.getRoomSize() + x, 0, iz * level.getRoomSize() + z);
                            final GenerationRoomType finalRoomType = roomType;
                            Bukkit.getScheduler().runTask(Shotcave.instance, () -> {
                                for (int floor = 0; floor < level.getFloors(); floor++)
                                    spawnMob(game, blockLoc, floor, finalRoomType);
                            });
                        }
                    }
                }
            }
        });
    }

    public Level getLevel() {
        return level;
    }

    public int getMobSpawnChance() {
        return mobSpawnChance;
    }

    public int getTotalChance() {
        return totalChance;
    }

    public ArrayList<MobSpawn> getMobs() {
        return mobs;
    }

}
