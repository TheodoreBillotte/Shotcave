package fr.theobosse.roguelike.generation;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.util.noise.PerlinNoiseGenerator;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class DungeonGenerator {

    private final int dungeonRooms;
    private final int gridSize;
    private final int roomSize;
    private final int roomHeight;
    private final int branchSize;
    private final int branchSpawnChance;
    private final int mainRotationChance;
    private final Material[] dungeonBlocks;

    private final GenerationRoomType[][] maze;
    private final PerlinNoiseGenerator noiseGenerator;

    private final List<Room>[] rooms = new List[Room.RoomType.values().length];
    private final Level level;

    public DungeonGenerator(int dungeonRooms, int gridSize, int roomSize, int roomHeight, int branchSpawnChance, int branchSize, int mainRotationChance, Material[] dungeonBlocks, Level level) {
        this.dungeonRooms = dungeonRooms;
        this.gridSize = gridSize;
        this.roomSize = roomSize;
        this.roomHeight = roomHeight;
        this.branchSpawnChance = branchSpawnChance;
        this.branchSize = branchSize;
        this.mainRotationChance = mainRotationChance;
        this.dungeonBlocks = dungeonBlocks;
        this.level = level;

        for (int i = 0; i < rooms.length; i++)
            rooms[i] = new ArrayList<>();

        this.maze = new GenerationRoomType[this.gridSize][this.gridSize];
        this.noiseGenerator = new PerlinNoiseGenerator(42);
        clearMaze();
    }

    private void clearMaze() {
        for (int i = 0; i < gridSize; i++)
            for (int j = 0; j < gridSize; j++)
                maze[i][j] = GenerationRoomType.VOID;
    }

    private void generateMaze() {
        int x = 0, y = 0, i = 0;
        Vector2i mov = new Vector2i(1, 0);
        Stack<MazeMove> stack = new Stack<>();

        while (i < dungeonRooms) {
            maze[x][y] = (i == 0) ? GenerationRoomType.START : (i == dungeonRooms - 1) ? GenerationRoomType.END : GenerationRoomType.ROOM;

            if (!findValidMove(mov, x, y)) {
                if (stack.empty()) {
                    break;
                } else {
                    MazeMove move = stack.pop();
                    x = move.x;
                    y = move.y;
                }
            } else {
                stack.push(new MazeMove(x, y));
                x += mov.x;
                y += mov.y;
                i++;
            }
        }

        for (MazeMove move : stack) {
            int rnd = (int) (Math.random() * 100);
            if (rnd < 100 - branchSpawnChance) continue;
            x = move.x;
            y = move.y;
            if (maze[x][y] == GenerationRoomType.ROOM)
                generateBranch(x, y);
        }
    }

    private void findNewDir(Vector2i mov) {
        int dir = (int) (Math.random() * 100);
        if (dir < 100 - mainRotationChance * 2) return;
        if (dir < 100 - mainRotationChance) rotateLeft(mov);
        else rotateRight(mov);
    }

    private void generateBranch(int x, int y) {
        Vector2i mov = new Vector2i(1, 0);
        if (!findValidMove(mov, x, y))
            return;
        int newX = x + mov.x;
        int newY = y + mov.y;

        for (int i = 0; i < branchSize; i++) {
            if (newX < 0 || newX >= gridSize || newY < 0 || newY >= gridSize || maze[newX][newY] != GenerationRoomType.VOID)
                return;
            maze[newX][newY] = GenerationRoomType.BRANCH;
            x = newX;
            y = newY;
            newX = x + mov.x;
            newY = y + mov.y;
        }
    }

    private boolean findValidMove(Vector2i mov, int x, int y) {
        findNewDir(mov);
        int newX = x + mov.x;
        int newY = y + mov.y;

        for (int i = 0; i < 3; i++) {
            if (newX < 0 || newX >= gridSize || newY < 0 || newY >= gridSize || maze[newX][newY] != GenerationRoomType.VOID) {
                rotateRight(mov);
                newX = x + mov.x;
                newY = y + mov.y;
            } else return true;
        }
        return false;
    }

    private void rotateLeft(Vector2i mov) {
        int x = mov.x;
        mov.x = mov.y;
        mov.y = -x;
    }

    private void rotateRight(Vector2i mov) {
        int x = mov.x;
        mov.x = -mov.y;
        mov.y = x;
    }

    private Material getRandomDungeonBlock(int x, int y, int z) {
        double scale = 0.3;
        double scaleBig = 0.05;
        double r = noiseGenerator.noise(x*scale, y*scale, z*scale);
        double rBig = noiseGenerator.noise(x*scaleBig + 4269, y*scaleBig + 4269, z*scaleBig + 4269);

        r = Math.min(Math.max(-1.0f, r * 2.0f + rBig), 1.0f);
        r = r/2 + 0.5f;

        return dungeonBlocks[(int) Math.floor(r * dungeonBlocks.length * 0.99)];
    }

    private Material getRandomDungeonBlock() {
        return dungeonBlocks[(int) (Math.random() * dungeonBlocks.length)];
    }

    public void generate(Location location) {
        generateMaze();
        World world = location.getWorld();
        if (world == null) return;

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (maze[i][j] != GenerationRoomType.VOID) {
                    spawnRoom(location, i, j);
                    spawnWalls(location, i, j);
                }
            }
        }
        clearMaze();
    }

    private int getRoomRotation(int i, int j, Room.RoomType type) {
        if (type == Room.RoomType.DEAD_END) {
            if (i > 0 && maze[i - 1][j] != GenerationRoomType.VOID) return 0;
            if (i < gridSize - 1 && maze[i + 1][j] != GenerationRoomType.VOID) return 2;
            if (j > 0 && maze[i][j - 1] != GenerationRoomType.VOID) return 1;
            if (j < gridSize - 1 && maze[i][j + 1] != GenerationRoomType.VOID) return 3;
        }
        if (type == Room.RoomType.TUNNEL) {
            int rnd = (int) (Math.random() * 2) * 2;
            if (i > 0 && maze[i - 1][j] != GenerationRoomType.VOID && i < gridSize - 1 && maze[i + 1][j] != GenerationRoomType.VOID) return rnd;
            if (j > 0 && maze[i][j - 1] != GenerationRoomType.VOID && j < gridSize - 1 && maze[i][j + 1] != GenerationRoomType.VOID) return 1 + rnd;
        }
        if (type == Room.RoomType.ONE_WALL) {
            if (i < gridSize - 1 && maze[i + 1][j] != GenerationRoomType.VOID) return 0;
            if (j < gridSize - 1 && maze[i][j + 1] != GenerationRoomType.VOID) return 3;
            if (i > 0 && maze[i - 1][j] != GenerationRoomType.VOID) return 2;
            if (j > 0 && maze[i][j - 1] != GenerationRoomType.VOID) return 1;
        }
        if (type == Room.RoomType.CORNER) {
            if (i < gridSize - 1 && maze[i + 1][j] == GenerationRoomType.VOID) return 0;
            if (j > 0 && maze[i][j - 1] != GenerationRoomType.VOID) return 1;
            if (i > 0 && maze[i - 1][j] != GenerationRoomType.VOID) return 2;
            if (j < gridSize - 1 && maze[i][j + 1] != GenerationRoomType.VOID) return 3;
        }

        return (int) (Math.random() * 4);
    }

    private Room.RoomType getRoomType(int i, int j) {
        GenerationRoomType type = maze[i][j];

        if (type == GenerationRoomType.START) return Room.RoomType.ENTRY;
        if (type == GenerationRoomType.END) return Room.RoomType.BOSS;

        int cnt = 0;
        if (i > 0 && maze[i - 1][j] != GenerationRoomType.VOID) cnt++;
        if (i < gridSize - 1 && maze[i + 1][j] != GenerationRoomType.VOID) cnt++;
        if (j > 0 && maze[i][j - 1] != GenerationRoomType.VOID) cnt++;
        if (j < gridSize - 1 && maze[i][j + 1] != GenerationRoomType.VOID) cnt++;

        if (cnt == 1)
            return Room.RoomType.DEAD_END;
        if (cnt == 2)
            if (i > 0 && i < gridSize - 1 && maze[i - 1][j] == maze[i + 1][j])
                return Room.RoomType.TUNNEL;
            else
                return Room.RoomType.CORNER;
        if (cnt == 3)
            return Room.RoomType.ONE_WALL;
        return Room.RoomType.OPEN_SPACE;
    }

    private void executeRotation(Vector3i pos, int rotation) {
        if (rotation == 0) return;
        if (rotation == 1) {
            int x = pos.x;
            pos.x = roomSize - pos.z - 1;
            pos.z = x;
        }
        if (rotation == 2) {
            pos.x = roomSize - pos.x - 1;
            pos.z = roomSize - pos.z - 1;
        }
        if (rotation == 3) {
            int x = pos.x;
            pos.x = pos.z;
            pos.z = roomSize - x - 1;
        }
    }

    private void spawnRoom(Location loc, int i, int j) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();

        int roomX = x + i * roomSize;
        int roomZ = z + j * roomSize;

        World world = loc.getWorld();
        assert world != null;

        Room.RoomType type = getRoomType(i, j);
        List<Room> rooms = this.rooms[type.id];
        int roomRotation = getRoomRotation(i, j, type);

        int rnd = (int) (Math.random() * rooms.size());
        Room spawnedRoom = rooms.get(rnd);

        Vector3i pos = new Vector3i(0, 0, 0);
        BlockData data;

        for (int k = 0; k < roomSize; k++) {
            int blockX = roomX + k;
            pos.x = k;

            for (int m = 0; m < roomSize; m++) {
                int blockZ = roomZ + m;
                pos.z = m;

                for (int n = 0; n < roomHeight; n++) {
                    int blockY = y + n;
                    pos.y = n;

                    executeRotation(pos, roomRotation);
                    System.out.println(pos);
                    data = spawnedRoom.getBlocks().get(pos);
                    if (data != null) {
                        if (data.getMaterial().equals(Material.SPONGE)) {
                            world.getBlockAt(blockX, blockY, blockZ).setType(getRandomDungeonBlock(blockX, blockY, blockZ), false);
                        } else {
                            data.rotate(StructureRotation.values()[roomRotation]);
                            world.getBlockAt(blockX, blockY, blockZ).setBlockData(data, false);
                        }
                    }
                }

                level.getNaturalSpawn().spawnMob(new Location(world, blockX, y + 1, blockZ));
            }
        }
    }

    private void spawnWalls(Location loc, int i, int j) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        World world = loc.getWorld();
        assert world != null;

        for (int k = 0; k < roomSize; k++) {
            for (int m = 0; m < roomHeight; m++) {
                if (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * roomSize - 1, y + m, z + j * roomSize + k);
                    world.getBlockAt(x + i * roomSize - 1, y + m, z + j * roomSize + k).setType(mat, false);
                }
                if (i == gridSize - 1 || maze[i + 1][j] == GenerationRoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + (i + 1) * roomSize, y + m, z + j * roomSize + k);
                    world.getBlockAt(x + (i + 1) * roomSize, y + m, z + j * roomSize + k).setType(mat, false);
                }
                if (j == 0 || maze[i][j - 1] == GenerationRoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * roomSize + k, y + m, z + j * roomSize - 1);
                    world.getBlockAt(x + i * roomSize + k, y + m, z + j * roomSize - 1).setType(mat, false);
                }
                if (j == gridSize - 1 || maze[i][j + 1] == GenerationRoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * roomSize + k, y + m, z + (j + 1) * roomSize);
                    world.getBlockAt(x + i * roomSize + k, y + m, z + (j + 1) * roomSize).setType(mat, false);
                }
            }
        }
    }

    public int getMainRotationChance() {
        return mainRotationChance;
    }

    public int getDungeonRooms() {
        return dungeonRooms;
    }

    public int getBranchSpawnChance() {
        return branchSpawnChance;
    }

    public int getBranchSize() {
        return branchSize;
    }

    public int getGridSize() {
        return gridSize;
    }

    public int getRoomSize() {
        return roomSize;
    }

    public int getRoomHeight() {
        return roomHeight;
    }

    public Material[] getDungeonBlocks() {
        return dungeonBlocks;
    }

    public PerlinNoiseGenerator getNoiseGenerator() {
        return noiseGenerator;
    }

    public GenerationRoomType[][] getMaze() {
        return maze;
    }

    public List<Room>[] getRooms() {
        return rooms;
    }

    private static class MazeMove {
        public int x;
        public int y;

        public MazeMove(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private enum GenerationRoomType {
        VOID,
        START,
        END,
        ROOM,
        BRANCH
    }
}
