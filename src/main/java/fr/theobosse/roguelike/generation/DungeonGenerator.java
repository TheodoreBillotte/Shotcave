package fr.theobosse.roguelike.generation;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.util.noise.PerlinNoiseGenerator;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.util.List;
import java.util.Stack;

public class DungeonGenerator {
    private final Level level;

    private final DungeonGenerator.GenerationRoomType[][] maze;
    private final PerlinNoiseGenerator noiseGenerator;

    public DungeonGenerator(Level level) {
        this.level = level;

        this.maze = new GenerationRoomType[this.level.getGridSize()][this.level.getGridSize()];
        this.noiseGenerator = new PerlinNoiseGenerator(42);
        clearMaze();
    }

    private void clearMaze() {
        for (int i = 0; i < level.getGridSize(); i++)
            for (int j = 0; j < level.getGridSize(); j++)
                maze[i][j] = GenerationRoomType.VOID;
    }

    private void generateMaze() {
        int mid = (int) (level.getGridSize() / 2);
        int x = mid, y = mid, i = 0;
        Vector2i mov = new Vector2i(1, 0);
        Stack<MazeMove> stack = new Stack<>();

        while (i < level.getDungeonRooms()) {
            maze[x][y] = (i == 0) ? GenerationRoomType.START : GenerationRoomType.ROOM;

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
                if (i == level.getDungeonRooms())
                    maze[x][y] = GenerationRoomType.END;
            }
        }

        for (MazeMove move : stack) {
            int rnd = (int) (Math.random() * 100);
            if (rnd < 100 - level.getBranchSpawnChance()) continue;
            x = move.x;
            y = move.y;
            if (maze[x][y] == GenerationRoomType.ROOM)
                generateBranch(x, y);
        }
    }

    private void findNewDir(Vector2i mov) {
        int dir = (int) (Math.random() * 100);
        if (dir < 100 - level.getMainRotationChance() * 2) return;
        if (dir < 100 - level.getMainRotationChance()) rotateLeft(mov);
        else rotateRight(mov);
    }

    private void findNewBranchDir(Vector2i mov) {
        int dir = (int) (Math.random() * 100);
        if (dir < 100 - level.getBranchRotationChance() * 2) return;
        if (dir < 100 - level.getBranchRotationChance()) rotateLeft(mov);
        else rotateRight(mov);
    }

    private void generateBranch(int x, int y) {
        Vector2i mov = new Vector2i(1, 0);
        int newX, newY;

        for (int i = 0; i < level.getBranchSize(); i++) {
            if (!findValidBranchMove(mov, x, y))
                return;
            newX = x + mov.x;
            newY = y + mov.y;
            maze[newX][newY] = GenerationRoomType.BRANCH;
            x = newX;
            y = newY;
        }
    }

    private boolean findValidMove(Vector2i mov, int x, int y) {
        findNewBranchDir(mov);
        int newX = x + mov.x;
        int newY = y + mov.y;

        for (int i = 0; i < 3; i++) {
            if (newX < 0 || newX >= level.getGridSize() || newY < 0 || newY >= level.getGridSize() || maze[newX][newY] != GenerationRoomType.VOID) {
                rotateRight(mov);
                newX = x + mov.x;
                newY = y + mov.y;
            } else return true;
        }
        return false;
    }

    private boolean findValidBranchMove(Vector2i mov, int x, int y) {
        findNewDir(mov);
        int newX = x + mov.x;
        int newY = y + mov.y;

        for (int i = 0; i < 3; i++) {
            if (newX < 0 || newX >= level.getGridSize() || newY < 0 || newY >= level.getGridSize() || maze[newX][newY] != GenerationRoomType.VOID) {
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

        return level.getDungeonBlocks()[(int) Math.floor(r * level.getDungeonBlocks().length * 0.99)];
    }

    public Material getRandomDungeonBlock(Location loc) {
        return getRandomDungeonBlock(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }

    public void generate(Location location) {
        generateMaze();
        World world = location.getWorld();
        if (world == null) return;

        for (int i = 0; i < level.getGridSize(); i++) {
            for (int j = 0; j < level.getGridSize(); j++) {
                if (maze[i][j] != GenerationRoomType.VOID) {
                    spawnWalls(location, i, j);
                    spawnRoom(location, i, j);
                }
            }
        }
        clearMaze();
    }

    private int getRoomRotation(int i, int j, Room.RoomType type) {
        if (type == Room.RoomType.DEAD_END) {
            if (i > 0 && maze[i - 1][j] != GenerationRoomType.VOID) return 3;
            if (i < level.getGridSize() - 1 && maze[i + 1][j] != GenerationRoomType.VOID) return 1;
            if (j > 0 && maze[i][j - 1] != GenerationRoomType.VOID) return 0;
            return 2;
        }
        if (type == Room.RoomType.TUNNEL) {
            int rnd = ((int) (Math.random() * 2)) * 2;
            if ((i == level.getGridSize() - 1 || maze[i + 1][j] == GenerationRoomType.VOID) && (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID)) return rnd;
            return 1 + rnd;
        }
        if (type == Room.RoomType.ONE_WALL) {
            if (i == level.getGridSize() - 1 || maze[i + 1][j] == GenerationRoomType.VOID) return 0;
            if (j == level.getGridSize() - 1 || maze[i][j + 1] == GenerationRoomType.VOID) return 1;
            if (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) return 2;
            return 3;
        }
        if (type == Room.RoomType.CORNER) {
            if (i == level.getGridSize() - 1 || maze[i + 1][j] == GenerationRoomType.VOID) {
                if (j == level.getGridSize() - 1 || maze[i][j + 1] == GenerationRoomType.VOID) return 1;
                return 0;
            }
            if (j == level.getGridSize() - 1 || maze[i][j + 1] == GenerationRoomType.VOID) return 2;
            return 3;
        }

        return (int) (Math.random() * 4);
    }

    private Room.RoomType getRoomType(int i, int j) {
        GenerationRoomType type = maze[i][j];

        if (type == GenerationRoomType.START) return Room.RoomType.ENTRY;
        if (type == GenerationRoomType.END) return Room.RoomType.BOSS;

        int cnt = 0;
        if (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) cnt++;
        if (i == level.getGridSize() - 1 || maze[i + 1][j] == GenerationRoomType.VOID) cnt++;
        if (j == 0 || maze[i][j - 1] == GenerationRoomType.VOID) cnt++;
        if (j == level.getGridSize() - 1 || maze[i][j + 1] == GenerationRoomType.VOID) cnt++;

        if (cnt == 3)
            return Room.RoomType.DEAD_END;
        if (cnt == 2)
            if (((i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) && (i == level.getGridSize() - 1 || maze[i + 1][j] == GenerationRoomType.VOID)) ||
                    ((j == 0 || maze[i][j - 1] == GenerationRoomType.VOID) && (j == level.getGridSize() - 1 || maze[i][j + 1] == GenerationRoomType.VOID)))
                return Room.RoomType.TUNNEL;
            else
                return Room.RoomType.CORNER;
        if (cnt == 1)
            return Room.RoomType.ONE_WALL;
        return Room.RoomType.OPEN_SPACE;
    }

    private void executeRotation(Vector3i pos, int rotation) {
        if (rotation == 0) return;
        int originalX = pos.x;
        int originalZ = pos.z;
        if (rotation == 1) {
            pos.x = originalZ;
            pos.z = level.getRoomSize() - originalX - 1;
        }
        if (rotation == 2) {
            pos.x = level.getRoomSize() - originalX - 1;
            pos.z = level.getRoomSize() - originalZ - 1;
        }
        if (rotation == 3) {
            pos.x = level.getRoomSize() - originalZ - 1;
            pos.z = originalX;
        }
    }

    private Room getRoomToSpawn(Room.RoomType type) {
        List<Room> rooms = level.getRooms()[type.id];
        int weightSum = 0;
        for (Room room : rooms)
            weightSum += room.getWeight();

        int rnd = (int) (Math.random() * weightSum);
        for (Room room : rooms) {
            rnd -= room.getWeight();
            if (rnd <= 0) return room;
        }
        return rooms.get(0);
    }

    private void spawnRoom(Location loc, int roomPosX, int roomPosZ) {
        int x = loc.getBlockX();
        int y = loc.getBlockY();
        int z = loc.getBlockZ();

        int roomX = x + roomPosX * level.getRoomSize();
        int roomZ = z + roomPosZ * level.getRoomSize();

        World world = loc.getWorld();
        assert world != null;

        Room.RoomType type = getRoomType(roomPosX, roomPosZ);
        int roomRotation = getRoomRotation(roomPosX, roomPosZ, type);
        StructureRotation rotation = StructureRotation.values()[roomRotation];
        Room spawnedRoom = getRoomToSpawn(type);

        Vector3i pos = new Vector3i(0, 0, 0);
        Room.RoomBlockData data;

        for (int ix = 0; ix < level.getRoomSize(); ix++) {
            int blockX = roomX + ix;
            pos.x = ix;

            for (int iz = 0; iz < level.getRoomSize(); iz++) {
                int blockZ = roomZ + iz;
                pos.z = iz;

                for (int iy = 0; iy < level.getRoomHeight(); iy++) {
                    int blockY = y + iy;
                    pos.y = iy;

                    Vector3i rotatedPos = new Vector3i(pos);
                    executeRotation(rotatedPos, roomRotation);

                    data = spawnedRoom.getBlocks().get(rotatedPos);
                    Block block = world.getBlockAt(blockX, blockY, blockZ);
                    if (data != null) {
                        data.block().spawnBlock(this, block.getLocation(), data.data());
                        BlockData blockData = block.getBlockData();
                        blockData.rotate(rotation);
                        block.setBlockData(blockData, false);
                    } else {
                        block.setType(Material.AIR, false);
                    }
                }
                if (type != Room.RoomType.ENTRY && type != Room.RoomType.BOSS)
                    level.getNaturalSpawn().spawnMob(new Location(world, blockX, y, blockZ));
            }
        }
    }

    private void spawnWalls(Location loc, int i, int j) {
        int roomSize = level.getRoomSize(), roomHeight = level.getRoomHeight(), gridSize = level.getGridSize();
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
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

    public PerlinNoiseGenerator getNoiseGenerator() {
        return noiseGenerator;
    }

    public DungeonGenerator.GenerationRoomType[][] getMaze() {
        return maze;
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

    public record GenerationInfo(int endX, int endY, int spawnedMobs) { }
}
