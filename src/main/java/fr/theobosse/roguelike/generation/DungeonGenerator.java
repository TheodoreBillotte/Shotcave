package fr.theobosse.roguelike.generation;

import fr.theobosse.roguelike.tools.Configs;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.noise.PerlinNoiseGenerator;
import org.joml.Vector2i;

import java.util.Collection;
import java.util.Stack;

public class DungeonGenerator {

    private final int DUNGEON_ROOMS = 100;
    private final int GRID_SIZE = 20;
    private final int ROOM_SIZE = 4;
    private final int BRANCH_SIZE = 4;
    private final int BRANCH_SPAWN_CHANCE = 20;
    private final int MAIN_ROTATION_CHANCE = 25;
    private final int WALL_HEIGHT = 5;
    private final Material[] dungeonBlocks = {Material.COBBLESTONE, Material.MOSSY_COBBLESTONE, Material.MOSS_BLOCK};

    private final RoomType[][] maze;
    private PerlinNoiseGenerator noiseGenerator;

    public DungeonGenerator() {
        this.maze = new RoomType[GRID_SIZE][GRID_SIZE];
        this.noiseGenerator = new PerlinNoiseGenerator(42);

        for (int i = 0; i < GRID_SIZE; i++)
            for (int j = 0; j < GRID_SIZE; j++)
                maze[i][j] = RoomType.VOID;
        generateMaze();
    }

    private void generateMaze() {
        int x = 0, y = 0, i = 0;
        Vector2i mov = new Vector2i(1, 0);
        Stack<MazeMove> stack = new Stack<>();

        while (i < DUNGEON_ROOMS) {
            maze[x][y] = (i == 0) ? RoomType.START : (i == DUNGEON_ROOMS - 1) ? RoomType.END : RoomType.ROOM;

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
            if (rnd < 100 - BRANCH_SPAWN_CHANCE) continue;
            x = move.x;
            y = move.y;
            if (maze[x][y] == RoomType.ROOM)
                generateBranch(x, y);
        }
    }

    private void findNewDir(Vector2i mov) {
        int dir = (int) (Math.random() * 100);
        if (dir < 100 - MAIN_ROTATION_CHANCE * 2) return;
        if (dir < 100 - MAIN_ROTATION_CHANCE) rotateLeft(mov);
        else rotateRight(mov);
    }

    private void generateBranch(int x, int y) {
        Vector2i mov = new Vector2i(1, 0);
        if (!findValidMove(mov, x, y))
            return;
        int newX = x + mov.x;
        int newY = y + mov.y;

        for (int i = 0; i < BRANCH_SIZE; i++) {
            if (newX < 0 || newX >= GRID_SIZE || newY < 0 || newY >= GRID_SIZE || maze[newX][newY] != RoomType.VOID)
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
            if (newX < 0 || newX >= GRID_SIZE || newY < 0 || newY >= GRID_SIZE || maze[newX][newY] != RoomType.VOID) {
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
        World world = location.getWorld();
        if (world == null) return;

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (maze[i][j] != RoomType.VOID) {
                    spawnRoom(location, i, j);
                    spawnWalls(location, i, j);
                }
            }
        }
    }

    private void spawnRoom(Location loc, int i, int j) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        World world = loc.getWorld();
        assert world != null;

        for (int k = 0; k < ROOM_SIZE; k++) {
            for (int m = 0; m < ROOM_SIZE; m++) {
                int blockX = x + i * ROOM_SIZE + k;
                int blockZ = z + j * ROOM_SIZE + m;
                Material matFloor = getRandomDungeonBlock(blockX, y, blockZ);
                Material matCeil = getRandomDungeonBlock(blockX, y + WALL_HEIGHT, blockZ);

                if (maze[i][j] == RoomType.START) {
                    matFloor = Material.VERDANT_FROGLIGHT;
                } else if (maze[i][j] == RoomType.END) {
                    matFloor = Material.PEARLESCENT_FROGLIGHT;
                }
                world.getBlockAt(blockX, y, blockZ).setType(matFloor);
                world.getBlockAt(blockX, y + WALL_HEIGHT, blockZ).setType(matCeil);
            }
        }
    }

    private void spawnWalls(Location loc, int i, int j) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();
        World world = loc.getWorld();
        assert world != null;

        for (int k = 0; k < ROOM_SIZE; k++) {
            for (int m = 0; m < WALL_HEIGHT; m++) {
                if (i == 0 || maze[i - 1][j] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * ROOM_SIZE - 1, y + m, z + j * ROOM_SIZE + k);
                    world.getBlockAt(x + i * ROOM_SIZE - 1, y + m, z + j * ROOM_SIZE + k).setType(mat);
                }
                if (i == GRID_SIZE - 1 || maze[i + 1][j] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + (i + 1) * ROOM_SIZE, y + m, z + j * ROOM_SIZE + k);
                    world.getBlockAt(x + (i + 1) * ROOM_SIZE, y + m, z + j * ROOM_SIZE + k).setType(mat);
                }
                if (j == 0 || maze[i][j - 1] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * ROOM_SIZE + k, y + m, z + j * ROOM_SIZE - 1);
                    world.getBlockAt(x + i * ROOM_SIZE + k, y + m, z + j * ROOM_SIZE - 1).setType(mat);
                }
                if (j == GRID_SIZE - 1 || maze[i][j + 1] == RoomType.VOID) {
                    Material mat = getRandomDungeonBlock(x + i * ROOM_SIZE + k, y + m, z + (j + 1) * ROOM_SIZE);
                    world.getBlockAt(x + i * ROOM_SIZE + k, y + m, z + (j + 1) * ROOM_SIZE).setType(mat);
                }
            }
        }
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
