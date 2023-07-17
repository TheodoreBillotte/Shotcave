package fr.theobosse.roguelike.generation;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.util.noise.PerlinNoiseGenerator;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;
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

    private final RoomType[][] maze;
    private final PerlinNoiseGenerator noiseGenerator;

    private final List<Room>[] rooms = new List[RoomType.values().length];

    public DungeonGenerator(int dungeonRooms, int gridSize, int roomSize, int roomHeight, int branchSpawnChance, int branchSize, int mainRotationChance, Material[] dungeonBlocks) {
        this.dungeonRooms = dungeonRooms;
        this.gridSize = gridSize;
        this.roomSize = roomSize;
        this.roomHeight = roomHeight;
        this.branchSpawnChance = branchSpawnChance;
        this.branchSize = branchSize;
        this.mainRotationChance = mainRotationChance;
        this.dungeonBlocks = dungeonBlocks;

        for (int i = 0; i < rooms.length; i++)
            rooms[i] = new ArrayList<>();

        this.maze = new RoomType[this.gridSize][this.gridSize];
        this.noiseGenerator = new PerlinNoiseGenerator(42);
        clearMaze();
    }

    private void clearMaze() {
        for (int i = 0; i < gridSize; i++)
            for (int j = 0; j < gridSize; j++)
                maze[i][j] = RoomType.VOID;
    }

    private void generateMaze() {
        int x = 0, y = 0, i = 0;
        Vector2i mov = new Vector2i(1, 0);
        Stack<MazeMove> stack = new Stack<>();

        while (i < dungeonRooms) {
            maze[x][y] = (i == 0) ? RoomType.START : (i == dungeonRooms - 1) ? RoomType.END : RoomType.ROOM;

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
            if (maze[x][y] == RoomType.ROOM)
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
            if (newX < 0 || newX >= gridSize || newY < 0 || newY >= gridSize || maze[newX][newY] != RoomType.VOID)
                return;
            maze[newX][newY] = RoomType.BRANCH;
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
            if (newX < 0 || newX >= gridSize || newY < 0 || newY >= gridSize || maze[newX][newY] != RoomType.VOID) {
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
                if (maze[i][j] != RoomType.VOID) {
                    spawnRoom(location, i, j);
                    spawnWalls(location, i, j);
                }
            }
        }
        clearMaze();
    }

    private void spawnRoom(Location loc, int i, int j) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        World world = loc.getWorld();
        assert world != null;

        for (int k = 0; k < roomSize; k++) {
            for (int m = 0; m < roomSize; m++) {
                int blockX = x + i * roomSize + k;
                int blockZ = z + j * roomSize + m;
                Material matFloor = getRandomDungeonBlock(blockX, y, blockZ);
                Material matCeil = getRandomDungeonBlock(blockX, y + roomHeight, blockZ);

                if (maze[i][j] == RoomType.START) {
                    matFloor = Material.VERDANT_FROGLIGHT;
                } else if (maze[i][j] == RoomType.END) {
                    matFloor = Material.PEARLESCENT_FROGLIGHT;
                }
                world.getBlockAt(blockX, y, blockZ).setType(matFloor);
                world.getBlockAt(blockX, y + roomHeight, blockZ).setType(matCeil);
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
                if (i == 0 || maze[i - 1][j] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * roomSize - 1, y + m, z + j * roomSize + k);
                    world.getBlockAt(x + i * roomSize - 1, y + m, z + j * roomSize + k).setType(mat);
                }
                if (i == gridSize - 1 || maze[i + 1][j] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + (i + 1) * roomSize, y + m, z + j * roomSize + k);
                    world.getBlockAt(x + (i + 1) * roomSize, y + m, z + j * roomSize + k).setType(mat);
                }
                if (j == 0 || maze[i][j - 1] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * roomSize + k, y + m, z + j * roomSize - 1);
                    world.getBlockAt(x + i * roomSize + k, y + m, z + j * roomSize - 1).setType(mat);
                }
                if (j == gridSize - 1 || maze[i][j + 1] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * roomSize + k, y + m, z + (j + 1) * roomSize);
                    world.getBlockAt(x + i * roomSize + k, y + m, z + (j + 1) * roomSize).setType(mat);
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

    public RoomType[][] getMaze() {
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

    private enum RoomType {
        VOID,
        START,
        END,
        ROOM,
        BRANCH
    }
}
