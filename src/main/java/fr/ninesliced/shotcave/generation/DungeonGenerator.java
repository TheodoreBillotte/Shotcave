package fr.ninesliced.shotcave.generation;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.game.GameState;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.generation.BossRoomInfo;
import fr.ninesliced.shotcave.api.generation.MazeInfo;
import fr.ninesliced.shotcave.api.generation.generator.Generator;
import fr.ninesliced.shotcave.api.generation.generator.IDungeonGenerator;
import fr.ninesliced.shotcave.api.generation.rooms.GenerationRoomType;
import fr.ninesliced.shotcave.api.generation.rooms.IRoom;
import fr.ninesliced.shotcave.api.generation.rooms.RoomBlockData;
import fr.ninesliced.shotcave.api.generation.rooms.RoomType;
import fr.ninesliced.shotcave.manager.GeneratorManager;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3f;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DungeonGenerator implements IDungeonGenerator {
    private final Level level;
    private Random random;
    private final int dungeonRooms;
    private final int roomSize;
    private final int roomHeight;
    private final int branchSpawnChance;
    private final int branchSize;
    private final int mainRotationChance;
    private final int branchRotationChance;
    private final int treasureSpawnChance;
    private final int mainWidth;
    private final int branchWidth;
    private final String generatorType;
    private final boolean mainCollision;
    private final boolean branchCollision;
    private final int branchDepth;
    private final int bossRoomSize;
    private final int bossEntryOffset;
    private int shopToSpawn = 0;
    private static final char[] ROOM_CHARS = {'.', 'S', 'E', 'X', 'B', 'Y', 'D', 'T'};

    public DungeonGenerator(Level level, ConfigurationSection section) {
        this.level = level;
        this.random = null;

        this.generatorType = section.getString("type", "SNAKE");
        this.dungeonRooms = section.getInt("dungeon-rooms", 100);
        this.roomSize = section.getInt("room-size", 4);
        this.roomHeight = section.getInt("room-height", 8);
        this.branchSpawnChance = section.getInt("branch-spawn-chance", 20);
        this.branchSize = section.getInt("branch-length", 4);
        this.mainRotationChance = section.getInt("main-rotation-chance", 25);
        this.branchRotationChance = section.getInt("branch-rotation-chance", 25);
        this.treasureSpawnChance = section.getInt("treasure-spawn-chance", 10);
        this.mainWidth = section.getInt("main-width", 2);
        this.branchWidth = section.getInt("branch-width", 1);
        this.mainCollision = section.getBoolean("main-collision", false);
        this.branchCollision = section.getBoolean("branch-collision", false);
        this.branchDepth = section.getInt("branch-depth", 1);
        this.bossRoomSize = section.getInt("boss-room-size", 1);
        this.bossEntryOffset = section.getInt("boss-entry-offset", 3);
    }

    public Random getRandom() {
        return random;
    }

    private void clearMaze(GenerationRoomType[][] maze) {
        for (int i = 0; i < maze.length; i++)
            for (int j = 0; j < maze.length; j++)
                maze[i][j] = GenerationRoomType.VOID;
    }

    public void findNewDir(Vector2i mov) {
        int dir = random.nextInt(100);
        if (dir < 100 - mainRotationChance * 2) return;
        if (dir < 100 - mainRotationChance) rotateLeft(mov);
        else rotateRight(mov);
    }

    public void findNewBranchDir(Vector2i mov) {
        int dir = random.nextInt(100);
        if (dir < 100 - branchRotationChance * 2) return;
        if (dir < 100 - branchRotationChance) rotateLeft(mov);
        else rotateRight(mov);
    }

    public void rotateLeft(Vector2i mov) {
        int x = mov.x;
        mov.x = mov.y;
        mov.y = -x;
    }

    public void rotateRight(Vector2i mov) {
        int x = mov.x;
        mov.x = -mov.y;
        mov.y = x;
    }

    public void printMaze(GenerationRoomType[][] maze) {
        for (GenerationRoomType[] generationRoomTypes : maze) {
            for (GenerationRoomType generationRoomType : generationRoomTypes) {
                System.out.print(ROOM_CHARS[generationRoomType.ordinal()] + "  ");
            }
            System.out.println();
        }
    }

    public MazeInfo generate(IGame game, int floor, Location location, int size, Vector3i start, Vector offset) {
        GenerationRoomType[][] maze = new GenerationRoomType[size][size];
        this.random = game.getRandom();
        Generator generator;
        clearMaze(maze);
        shopToSpawn = 1;

        try {
            generator = GeneratorManager.getInstance().getGenerator(generatorType).getConstructor(IDungeonGenerator.class).newInstance(this);
        } catch (Exception ignored) {
            LoggerUtil.warning("§cDungeonGenerator.generate: An error occurred loading the Generator of type: " + generatorType + "!");
            return null;
        }

        MazeInfo info = generator.generateMaze(maze, start);
        info.offset().add(offset);
        World world = location.getWorld();
        if (world == null) return null;

        ArrayList<Vector2i> roomsToSpawn = new ArrayList<>();
        for (int z = 0; z < maze.length; z++) {
            for (int x = 0; x < maze.length; x++) {
                if (maze[z][x] != GenerationRoomType.VOID && maze[z][x] != GenerationRoomType.END) {
                    if (maze[z][x] == GenerationRoomType.START)
                        roomsToSpawn.addFirst(new Vector2i(x, z));
                    else
                        roomsToSpawn.add(new Vector2i(x, z));
                }
            }
        }

        if (game.getState() == GameState.ENDING)
            return info;

        // Register the exact per-game maze before any main-thread block task can run.
        // Cleanup can then always account for rooms spawned by this scheduler.
        game.getGenerationInfos().add(info);
        if (game.getState() == GameState.ENDING)
            return info;

        Location roomsLoc = location.clone().add(offset);
        new GenerationScheduler(game, this, roomsToSpawn, maze, roomsLoc, info.bossRoomInfo())
                .runTaskTimer(Shotcave.instance, 0, 1);
        return info;
    }

    @Override
    public void clean(IGame game, Location location, Vector offset) {
        MazeInfo info = level.getMazeInfo();
        if (info != null)
            clean(game, location, offset, info.maze());
    }

    @Override
    public void clean(IGame game, Location location, Vector offset, GenerationRoomType[][] maze) {
        Location loc = location.clone().add(offset);
        new CleanScheduler(game, this, maze, loc).runTaskTimer(Shotcave.instance, 0, 1);
    }

    private int getRoomRotation(GenerationRoomType[][] maze, int i, int j, RoomType type) {
        if (type == RoomType.DEAD_END || type == RoomType.TREASURE) {
            if (i > 0 && maze[j][i - 1] != GenerationRoomType.VOID)
                return 3;

            if (i < maze.length - 1 && maze[j][i + 1] != GenerationRoomType.VOID)
                return 1;

            if (j > 0 && maze[j - 1][i] != GenerationRoomType.VOID)
                return 0;
            return 2;
        }

        if (type == RoomType.TUNNEL) {
            int rnd = random.nextInt(2) * 2;
            if ((i == maze.length - 1 || maze[j][i + 1] == GenerationRoomType.VOID) && (i == 0 || maze[j][i - 1] == GenerationRoomType.VOID))
                return rnd;
            return 1 + rnd;
        }

        if (type == RoomType.DOOR_CLOSED) {
            if (j < maze.length - 1 && maze[j + 1][i] == GenerationRoomType.ROOM)
                return 0;
            if (j > 0 && maze[j - 1][i] == GenerationRoomType.ROOM)
                return 2;
            if (i < maze.length - 1 && maze[j][i + 1] == GenerationRoomType.ROOM)
                return 3;
            return 1;
        }

        if (type == RoomType.ONE_WALL) {
            if (i == maze.length - 1 || maze[j][i + 1] == GenerationRoomType.VOID)
                return 0;

            if (j == maze.length - 1 || maze[j + 1][i] == GenerationRoomType.VOID)
                return 1;

            if (i == 0 || maze[j][i - 1] == GenerationRoomType.VOID)
                return 2;
            return 3;
        }

        if (type == RoomType.CORNER) {
            if (i == maze.length - 1 || maze[j][i + 1] == GenerationRoomType.VOID) {
                if (j == maze.length - 1 || maze[j + 1][i] == GenerationRoomType.VOID)
                    return 1;
                return 0;
            }
            if (j == maze.length - 1 || maze[j + 1][i] == GenerationRoomType.VOID)
                return 2;
            return 3;
        }

        return random.nextInt(4);
    }

    private RoomType getRoomType(GenerationRoomType[][] maze, int i, int j) {
        GenerationRoomType type = maze[j][i];

        if (type == GenerationRoomType.START)
            return RoomType.ENTRY;

        if (type == GenerationRoomType.END)
            return RoomType.BOSS_CLOSED;

        if (type == GenerationRoomType.DOOR)
            return RoomType.DOOR_CLOSED;

        if (type == GenerationRoomType.TREASURE)
            return RoomType.TREASURE;

        int cnt = 0;
        if (i == 0 || maze[j][i - 1] == GenerationRoomType.VOID) cnt++;
        if (i == maze.length - 1 || maze[j][i + 1] == GenerationRoomType.VOID) cnt++;
        if (j == 0 || maze[j - 1][i] == GenerationRoomType.VOID) cnt++;
        if (j == maze.length - 1 || maze[j + 1][i] == GenerationRoomType.VOID) cnt++;

        if (cnt == 3)
            return RoomType.DEAD_END;
        if (cnt == 2) {
            boolean isHorizontalTunnel = (i == 0 || maze[j][i - 1] == GenerationRoomType.VOID) && (i == maze.length - 1 || maze[j][i + 1] == GenerationRoomType.VOID);
            boolean isVerticalTunnel = (j == 0 || maze[j - 1][i] == GenerationRoomType.VOID) && (j == maze.length - 1 || maze[j + 1][i] == GenerationRoomType.VOID);
            if (isHorizontalTunnel || isVerticalTunnel)
                return RoomType.TUNNEL;
            else
                return RoomType.CORNER;
        }
        if (cnt == 1)
            return RoomType.ONE_WALL;
        return RoomType.OPEN_SPACE;
    }

    private IRoom getRoomToSpawn(RoomType type) {
        List<IRoom> rooms = level.getRooms()[type.ordinal()];
        int weightSum = 0;
        for (IRoom room : rooms)
            weightSum += room.getWeight();

        if (weightSum <= 0) return null;

        int rnd = random.nextInt(weightSum);
        for (IRoom room : rooms) {
            rnd -= room.getWeight();
            if (rnd <= 0) return room;
        }
        return null;
    }

    public void spawnRoom(IGame game, GenerationRoomType[][] maze, Location loc, int roomPosX, int roomPosZ) {
        RoomType type = getRoomType(maze, roomPosX, roomPosZ);
        int roomRotation = getRoomRotation(maze, roomPosX, roomPosZ, type);

        if (type == RoomType.DEAD_END && shopToSpawn > 0) {
            type = RoomType.SHOP;
            shopToSpawn--;
        }

        IRoom spawnedRoom = getRoomToSpawn(type);

        if (spawnedRoom == null) {
            LoggerUtil.warning("§cDungeonGenerator.spawnRoom: An error occurred loading the Room of type: " + type + "!");
            return;
        }

        spawnRoom(game, spawnedRoom, roomRotation, loc, roomPosX, roomPosZ);
    }

    public void spawnBossRoom(IGame game, BossRoomInfo bossRoomInfo, Location dungeonSpawnLoc, boolean open) {
        IRoom spawnedRoom = level.getRooms()[(open ? RoomType.BOSS_OPEN : RoomType.BOSS_CLOSED).ordinal()].get(0);

        if (spawnedRoom == null) {
            LoggerUtil.warning("§cDungeonGenerator.spawnBossRoom: An error occurred loading the Boss Room!");
            return;
        }

        int rotation = (bossRoomInfo.rotation() + 2) % 4;
        spawnRoom(game, spawnedRoom, rotation, dungeonSpawnLoc, bossRoomInfo.pos().x, bossRoomInfo.pos().y);
    }

    public void cleanRoom(IRoom room, Location location, Vector2i pos) {
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        int roomX = x + pos.x * getRoomSize();
        int roomZ = z + pos.y * getRoomSize();

        World world = location.getWorld();
        assert world != null;


        int xSize, zSize, ySize;
        Vector3f size = room == null ? null : room.getSize();
        if (size == null || size.x == 0 || size.y == 0 || size.z == 0) {
            xSize = roomSize;
            zSize = roomSize;
            ySize = roomHeight;
        } else {
            xSize = (int) size.x;
            zSize = (int) size.z;
            ySize = (int) size.y;
        }

        for (int ix = -1; ix < xSize + 1; ix++) {
            int blockX = roomX + ix;

            for (int iz = -1; iz < zSize + 1; iz++) {
                int blockZ = roomZ + iz;

                for (int iy = 0; iy < ySize + 1; iy++) {
                    int blockY = y + iy;

                    Block block = world.getBlockAt(blockX, blockY, blockZ);
                    if (block.getType() != Material.AIR)
                        block.setType(Material.AIR, false);
                }
            }
        }
    }

    public void spawnWalls(GenerationRoomType[][] maze, Location loc, int i, int j) {
        int gridSize = maze.length;
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        World world = loc.getWorld();
        assert world != null;

        for (int k = 0; k < roomSize; k++) {
            for (int m = 0; m < roomHeight; m++) {
                Vector3i relativePos = new Vector3i(i * roomSize + k, m, j * roomSize);
                if (i == 0 || maze[j][i - 1] == GenerationRoomType.VOID) {
                    Material mat = level.getWallDungeonBlock(new Vector3i(x + i * roomSize - 1, y + m, z + j * roomSize + k), relativePos, random);
                    world.getBlockAt(x + i * roomSize - 1, y + m, z + j * roomSize + k).setType(mat, false);
                }
                if (i == gridSize - 1 || maze[j][i + 1] == GenerationRoomType.VOID) {
                    Material mat = level.getWallDungeonBlock(new Vector3i(x + (i + 1) * roomSize, y + m, z + j * roomSize + k), relativePos, random);
                    world.getBlockAt(x + (i + 1) * roomSize, y + m, z + j * roomSize + k).setType(mat, false);
                }
                if (j == 0 || maze[j - 1][i] == GenerationRoomType.VOID) {
                    Material mat = level.getWallDungeonBlock(new Vector3i(x + i * roomSize + k, y + m, z + j * roomSize - 1), relativePos, random);
                    world.getBlockAt(x + i * roomSize + k, y + m, z + j * roomSize - 1).setType(mat, false);
                }
                if (j == gridSize - 1 || maze[j + 1][i] == GenerationRoomType.VOID) {
                    Material mat = level.getWallDungeonBlock(new Vector3i(x + i * roomSize + k, y + m, z + (j + 1) * roomSize), relativePos, random);
                    world.getBlockAt(x + i * roomSize + k, y + m, z + (j + 1) * roomSize).setType(mat, false);
                }
            }
        }
    }

    public void spawnBarriers(GenerationRoomType[][] maze, Location loc, int i, int j, Material toReplace, Material material) {
        int gridSize = maze.length;
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        World world = loc.getWorld();
        assert world != null;

        for (int k = 0; k < roomSize; k++) {
            for (int m = 0; m < roomHeight; m++) {
                Block block;
                if (!(i == 0 || maze[j][i - 1] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + i * roomSize, y + m, z + j * roomSize + k);
                    if (block.getType().equals(toReplace))
                        block.setType(material, false);
                }
                if (!(i == gridSize - 1 || maze[j][i + 1] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + (i + 1) * roomSize - 1, y + m, z + j * roomSize + k);
                    if (block.getType().equals(toReplace))
                        block.setType(material, false);
                }
                if (!(j == 0 || maze[j - 1][i] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + i * roomSize + k, y + m, z + j * roomSize);
                    if (block.getType().equals(toReplace))
                        block.setType(material, false);
                }
                if (!(j == gridSize - 1 || maze[j + 1][i] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + i * roomSize + k, y + m, z + (j + 1) * roomSize - 1);
                    if (block.getType().equals(toReplace))
                        block.setType(material, false);
                }
            }
        }
    }

    private void executeRotation(Vector3i pos, int rotation, Vector3f size) {
        if (rotation == 0) return;
        int originalX = pos.x;
        int originalZ = pos.z;
        if (rotation == 1) {
            pos.x = originalZ;
            pos.z = (int) (size.z - originalX - 1);
        }
        if (rotation == 2) {
            pos.x = (int) (size.x - originalX - 1);
            pos.z = (int) (size.z - originalZ - 1);
        }
        if (rotation == 3) {
            pos.x = (int) (size.x - originalZ - 1);
            pos.z = originalX;
        }
    }

    public void spawnRoom(IGame game, IRoom room, int rotation, Location loc, int roomPosX, int roomPosZ) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();

        int roomX = x + roomPosX * getRoomSize();
        int roomZ = z + roomPosZ * getRoomSize();

        World world = loc.getWorld();
        assert world != null;

        Vector3i pos = new Vector3i(0, 0, 0);
        RoomBlockData data;

        int xSize, zSize, ySize;
        Vector3f size = room.getSize();
        if (size == null || size.x == 0 || size.y == 0 || size.z == 0) {
            xSize = roomSize;
            zSize = roomSize;
            ySize = roomHeight;

            if (room.getType().equals(RoomType.BOSS_OPEN) || room.getType().equals(RoomType.BOSS_CLOSED)) {
                xSize *= bossRoomSize;
                zSize *= bossRoomSize;
            }
            size = new Vector3f(xSize, ySize, zSize);
        } else {
            xSize = (int) size.x;
            zSize = (int) size.z;
            ySize = (int) size.y;
        }

        for (int ix = 0; ix < xSize; ix++) {
            int blockX = roomX + ix;
            pos.x = ix;

            for (int iz = 0; iz < zSize; iz++) {
                int blockZ = roomZ + iz;
                pos.z = iz;

                for (int iy = 0; iy < ySize; iy++) {
                    int blockY = y + iy;
                    pos.y = iy;

                    Vector3i rotatedPos = new Vector3i(pos);
                    executeRotation(rotatedPos, rotation, size);

                    data = room.getBlocks().get(rotatedPos);
                    Block block = world.getBlockAt(blockX, blockY, blockZ);

                    if (data != null) {
                        if (data.block() == null) {
                            LoggerUtil.warning("§cDungeonGenerator.spawnRoom: An error occurred loading the RoomBlock of type: " + data.data() + ", in the room: " + room.getName() + "!");
                            continue;
                        }

                        data.block().spawnBlock(game, level, block.getLocation(), data.data(), rotatedPos);
                        BlockData blockData = block.getBlockData();
                        blockData.rotate(StructureRotation.values()[rotation]);
                        block.setBlockData(blockData, false);
                    } else {
                        block.setType(Material.AIR, false);
                    }
                }
            }
        }
    }

    public int getTreasureSpawnChance() {
        return treasureSpawnChance;
    }

    public int getDungeonRooms() {
        return dungeonRooms;
    }

    public int getMainRotationChance() {
        return mainRotationChance;
    }

    public int getBranchSpawnChance() {
        return branchSpawnChance;
    }

    public int getBranchSize() {
        return branchSize;
    }

    public int getBranchRotationChance() {
        return branchRotationChance;
    }

    public int getBranchWidth() {
        return branchWidth;
    }

    public int getPathWidth(boolean isBranch) {
        return isBranch ? branchWidth : mainWidth;
    }

    public int getMainWidth() {
        return mainWidth;
    }

    public int getRoomHeight() {
        return roomHeight;
    }

    public int getRoomSize() {
        return roomSize;
    }

    public int getBranchDepth() {
        return branchDepth;
    }

    public boolean isBranchCollision() {
        return branchCollision;
    }

    public boolean isMainCollision() {
        return mainCollision;
    }

    public int getBossRoomSize() {
        return bossRoomSize;
    }

    public int getBossEntryOffset() {
        return bossEntryOffset;
    }

    public String getGeneratorType() {
        return generatorType;
    }

    public Level getLevel() {
        return level;
    }

    private static class GenerationScheduler extends BukkitRunnable {

        private final ArrayList<Vector2i> roomsToSpawn;
        private final GenerationRoomType[][] maze;
        private final DungeonGenerator generator;
        private final Location roomsLoc;
        private final IGame game;
        private final BossRoomInfo bossRoomInfo;

        public GenerationScheduler(IGame game, DungeonGenerator generator, ArrayList<Vector2i> roomsToSpawn, GenerationRoomType[][] maze, Location roomsLoc, BossRoomInfo bossRoomInfo) {
            this.game = game;
            this.generator = generator;
            this.roomsToSpawn = roomsToSpawn;
            this.maze = maze;
            this.roomsLoc = roomsLoc;
            this.bossRoomInfo = bossRoomInfo;
        }

        @Override
        public void run() {
            if (game.getState() == GameState.ENDING) {
                this.cancel();
                return;
            }

            if (roomsToSpawn.isEmpty()) {
                generator.spawnBossRoom(game, bossRoomInfo, roomsLoc, false);
                game.levelGenerated();
                this.cancel();
                return;
            }

            Vector2i pos = roomsToSpawn.getFirst();
            roomsToSpawn.removeFirst();
            generator.spawnRoom(game, maze, roomsLoc, pos.x, pos.y);
            generator.spawnWalls(maze, roomsLoc, pos.x, pos.y);
        }
    }

    private static class CleanScheduler extends BukkitRunnable {

        private final GenerationRoomType[][] maze;
        private final DungeonGenerator generator;
        private final Location location;
        private final IGame game;
        private final int size;
        private final int maxPerTick;

        private int x = 0;
        private int z = 0;

        public CleanScheduler(IGame game, DungeonGenerator generator, GenerationRoomType[][] maze, Location location) {
            this.maxPerTick = Math.max(1, 5000 / (generator.getRoomSize() * generator.getRoomSize() * generator.getRoomHeight()));
            this.generator = generator;
            this.maze = maze;
            this.size = maze.length;
            this.location = location;
            this.game = game;
        }

        @Override
        public void run() {
            for (int i = 0; i < maxPerTick; i++) {
                if (x >= size) {
                    x = 0;
                    z++;

                    if (z >= size) {
                        this.game.levelCleaned();
                        this.cancel();
                        return;
                    }
                }

                if (maze[z][x] == GenerationRoomType.VOID) {
                    x++;
                    i--;
                    continue;
                }

                Vector2i pos = new Vector2i(x, z);
                this.generator.cleanRoom(null, location, pos);
                x++;
            }
        }
    }
}
