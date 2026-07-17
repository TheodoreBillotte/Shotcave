package fr.ninesliced.shotcave.generation;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.game.GameState;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.generation.ILevelFloor;
import fr.ninesliced.shotcave.api.generation.INaturalSpawn;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.generation.MobSpawn;
import fr.ninesliced.shotcave.api.generation.rooms.GenerationRoomType;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IMobConfig;
import fr.ninesliced.shotcave.tool.EntityUtil;
import fr.ninesliced.shotcave.tool.Recti;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3i;

public class NaturalSpawn implements INaturalSpawn {

    private final Level level;

    public NaturalSpawn(Level level) {
        this.level = level;
    }

    private IMobConfig getRandomMob(IGame game, int floor) {
        ILevelFloor levelFloor = level.getFloors().get(floor);
        int random = game.getRandom().nextInt(levelFloor.getTotalChance());
        for (MobSpawn mob : levelFloor.getMobs()) {
            random -= mob.chance();
            if (random <= 0) return mob.enemy();
        }
        throw new IllegalStateException("No mob found");
    }

    public IGameConfigurableEntity spawnMob(@Nullable IGame game, Location baseLoc, int floor, final GenerationRoomType roomType) {
        ILevelFloor levelFloor = level.getFloors().get(floor);
        if (game.getRandom().nextInt(100) > (levelFloor.getMobSpawnChance() * game.getPlayers().size() * (roomType == GenerationRoomType.ROOM ? 1 : 1.5)))
            return null;

        World world = baseLoc.getWorld();
        if (world == null)
            return null;

        Location loc = baseLoc.clone().add(.5, 0, .5);
        int floorHeight = level.getGenerator().getRoomHeight() / level.getFloors().size();
        IMobConfig mobConfig = getRandomMob(game, floor);
        for (int y = 0; y < floorHeight - 2; y++) {
            int yPos = baseLoc.getBlockY() + (floor * floorHeight) + y;
            loc.setY(yPos);
            if (EntityUtil.canSpawn(mobConfig.getEntityType(), loc)) {
                return mobConfig.spawn(loc, game, level.isBranchImportant() || roomType.equals(GenerationRoomType.ROOM));
            }
        }
        return null;
    }

    public void spawnMobs(IGame game, MazeInfo generation, Location loc) {
        Location spawnLoc = loc.clone();

        Bukkit.getScheduler().runTaskAsynchronously(Shotcave.instance, () -> {
            GenerationRoomType roomType;
            Vector3i start = generation.entrance();
            int protection = level.getMobSpawnProtection();
            int sx = start.x / level.getGenerator().getRoomSize();
            int sz = start.z / level.getGenerator().getRoomSize();
            int floors = level.getFloors().size();
            int roomSize = level.getGenerator().getRoomSize();
            Recti rect = new Recti(sx - protection, sz - protection, protection * 2, protection * 2);

            for (int iz = 0; iz < generation.maze().length; iz++) {
                for (int ix = 0; ix < generation.maze().length; ix++) {
                    if (rect.containsInclusive(ix, iz))
                        continue;
                    roomType = generation.maze()[iz][ix];
                    if (!(roomType == GenerationRoomType.ROOM || roomType == GenerationRoomType.BRANCH ||
                            roomType == GenerationRoomType.TREASURE || roomType == GenerationRoomType.TREASURE_TUNNEL))
                        continue;

                    for (int z = 0; z < roomSize; z++) {
                        for (int x = 0; x < roomSize; x++) {
                            Location blockLoc = spawnLoc.clone().add(ix * roomSize + x, 0, iz * roomSize + z);
                            final GenerationRoomType finalRoomType = roomType;
                            Bukkit.getScheduler().runTask(Shotcave.instance, () -> {
                                if (game.getState() != GameState.IN_GAME || game.getLevel() != level)
                                    return;
                                for (int floor = 0; floor < floors; floor++)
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
}
