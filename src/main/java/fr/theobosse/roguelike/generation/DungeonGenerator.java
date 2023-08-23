package fr.theobosse.roguelike.generation;

import fr.theobosse.roguelike.generation.generators.Generator;
import fr.theobosse.roguelike.generation.generators.Generators;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.GameMath;
import java.util.List;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.util.noise.PerlinNoiseGenerator;
import org.joml.Vector2i;
import org.joml.Vector3i;

public class DungeonGenerator {
  private final Level level;
  private final PerlinNoiseGenerator noiseGenerator;
  private final Random random;

  public DungeonGenerator(Level level) {
    this.noiseGenerator = new PerlinNoiseGenerator(42);
    this.level = level;
    this.random = new Random();
  }

  private void clearMaze(GenerationRoomType[][] maze) {
    for (int i = 0; i < maze.length; i++)
      for (int j = 0; j < maze.length; j++)
        maze[i][j] = GenerationRoomType.VOID;
  }

  public void findNewDir(Vector2i mov) {
    int dir = random.nextInt(100);
    if (dir < 100 - level.getMainRotationChance() * 2)
      return;
    if (dir < 100 - level.getMainRotationChance())
      rotateLeft(mov);
    else
      rotateRight(mov);
  }

  public void findNewBranchDir(Vector2i mov) {
    int dir = random.nextInt(100);
    if (dir < 100 - level.getBranchRotationChance() * 2)
      return;
    if (dir < 100 - level.getBranchRotationChance())
      rotateLeft(mov);
    else
      rotateRight(mov);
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

  private Material getWallDungeonBlock(Vector3i globalPos,
                                       Vector3i relativePos) {
    switch (level.getWallPattern()) {
            case PERLIN_NOISE -> {
                double scale = 0.3;
                double scaleBig = 0.05;
                double r = noiseGenerator.noise(globalPos.x * scale, globalPos.y * scale, globalPos.z * scale);
                double rBig = noiseGenerator.noise(globalPos.x * scaleBig + 4269, globalPos.y * scaleBig + 4269, globalPos.z * scaleBig + 4269);
                r = GameMath.clamp(r * 2.0f + rBig, -1.0f, 1.0f);
                r = r / 2 + 0.5f;
                return level.getDungeonBlocks()[(int) Math.floor(r * level.getDungeonBlocks().length * 0.99)];
            }
            case LINEAR -> {
                return level.getDungeonBlocks()[Math.min(level.getDungeonBlocks().length - 1, relativePos.y)];
            }
            case STRIPES -> {
                return level.getDungeonBlocks()[relativePos.y % level.getDungeonBlocks().length];
            }
            default -> {
                return level.getDungeonBlocks()[random.nextInt(level.getDungeonBlocks().length)];
            }
        }
    }

    public Material getWallDungeonBlock(Location loc, Vector3i pos) {
        return getWallDungeonBlock(new Vector3i(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()), pos);
    }

    public GenerationInfo generate(Location location, int size, Vector3i start) {
        GenerationRoomType[][] maze = new GenerationRoomType[size][size];
        Generator generator;
        clearMaze(maze);
        try {
            generator = Generators.getGenerator(level.getGeneratorType()).getConstructor(DungeonGenerator.class).newInstance(this);
        } catch (Exception ignored) {
            DebugUtil.warning("§cDungeonGenerator.generate: An error occurred loading the Generator of type: " + level.getGeneratorType() + "!");
            return null;
        }
        Vector3i end = generator.generateMaze(maze, start);
        World world = location.getWorld();
        if (world == null) return null;

        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze.length; j++) {
                if (maze[i][j] != GenerationRoomType.VOID) {
                    spawnWalls(maze, location, i, j);
                    spawnRoom(maze, location, i, j);
                }
            }
        }
        return new GenerationInfo(start, end, maze);
    }

    private int getRoomRotation(GenerationRoomType[][] maze, int i, int j, Room.RoomType type) {
        if (type == Room.RoomType.DEAD_END) {
            if (i > 0 && maze[i - 1][j] != GenerationRoomType.VOID) return 3;
            if (i < maze.length - 1 && maze[i + 1][j] != GenerationRoomType.VOID) return 1;
            if (j > 0 && maze[i][j - 1] != GenerationRoomType.VOID) return 0;
            return 2;
        }
        if (type == Room.RoomType.TUNNEL) {
            int rnd = ((int) (Math.random() * 2)) * 2;
            if ((i == maze.length - 1 || maze[i + 1][j] == GenerationRoomType.VOID) && (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID))
                return rnd;
            return 1 + rnd;
        }
        if (type == Room.RoomType.ONE_WALL) {
            if (i == maze.length - 1 || maze[i + 1][j] == GenerationRoomType.VOID) return 0;
            if (j == maze.length - 1 || maze[i][j + 1] == GenerationRoomType.VOID) return 1;
            if (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) return 2;
            return 3;
        }
        if (type == Room.RoomType.CORNER) {
            if (i == maze.length - 1 || maze[i + 1][j] == GenerationRoomType.VOID) {
                if (j == maze.length - 1 || maze[i][j + 1] == GenerationRoomType.VOID) return 1;
                return 0;
            }
            if (j == maze.length - 1 || maze[i][j + 1] == GenerationRoomType.VOID) return 2;
            return 3;
        }

        return (int) (Math.random() * 4);
    }

    private Room.RoomType getRoomType(GenerationRoomType[][] maze, int i, int j) {
        GenerationRoomType type = maze[i][j];

        if (type == GenerationRoomType.START) return Room.RoomType.ENTRY;
        if (type == GenerationRoomType.END) return Room.RoomType.BOSS;

        int cnt = 0;
        if (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) cnt++;
        if (i == maze.length - 1 || maze[i + 1][j] == GenerationRoomType.VOID) cnt++;
        if (j == 0 || maze[i][j - 1] == GenerationRoomType.VOID) cnt++;
        if (j == maze.length - 1 || maze[i][j + 1] == GenerationRoomType.VOID) cnt++;

        if (cnt == 3)
            return Room.RoomType.DEAD_END;
        if (cnt == 2)
            if (((i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) && (i == maze.length - 1 || maze[i + 1][j] == GenerationRoomType.VOID)) ||
                    ((j == 0 || maze[i][j - 1] == GenerationRoomType.VOID) && (j == maze.length - 1 || maze[i][j + 1] == GenerationRoomType.VOID)))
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
        List<Room> rooms = level.getRooms()[type.ordinal()];
        int weightSum = 0;
        for (Room room : rooms)
            weightSum += room.getWeight();

              int rnd = (int)(Math.random() * weightSum);
              for (Room room : rooms) {
                rnd -= room.getWeight();
                if (rnd <= 0)
                  return room;
              }
              return rooms.get(0);
            }

            private void spawnRoom(GenerationRoomType[][] maze, Location loc,
                                   int roomPosX, int roomPosZ) {
              int x = loc.getBlockX();
              int y = loc.getBlockY();
              int z = loc.getBlockZ();

              int roomX = x + roomPosX * level.getRoomSize();
              int roomZ = z + roomPosZ * level.getRoomSize();

              World world = loc.getWorld();
              assert world != null;

              Room.RoomType type = getRoomType(maze, roomPosX, roomPosZ);
              int roomRotation =
                  getRoomRotation(maze, roomPosX, roomPosZ, type);
              StructureRotation rotation =
                  StructureRotation.values()[roomRotation];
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
                      data.block().spawnBlock(this, block.getLocation(),
                                              data.data(), rotatedPos);
                      BlockData blockData = block.getBlockData();
                      blockData.rotate(rotation);
                      block.setBlockData(blockData, false);
                    } else {
                      block.setType(Material.AIR, false);
                    }
                  }
                }
              }
            }

            private void spawnWalls(GenerationRoomType[][] maze, Location loc,
                                    int i, int j) {
              int roomSize = level.getRoomSize(),
                  roomHeight = level.getRoomHeight(), gridSize = maze.length;
              int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
              World world = loc.getWorld();
              assert world != null;

              for (int k = 0; k < roomSize; k++) {
                for (int m = 0; m < roomHeight; m++) {
                  Vector3i relativePos =
                      new Vector3i(i * roomSize + k, m, j * roomSize);
                  if (i == 0 || maze[i - 1][j] == GenerationRoomType.VOID) {
                    Material mat = getWallDungeonBlock(
                        new Vector3i(x + i * roomSize - 1, y + m,
                                     z + j * roomSize + k),
                        relativePos);
                    world
                        .getBlockAt(x + i * roomSize - 1, y + m,
                                    z + j * roomSize + k)
                        .setType(mat, false);
                  }
                  if (i == gridSize - 1 ||
                      maze[i + 1][j] == GenerationRoomType.VOID) {
                    Material mat = getWallDungeonBlock(
                        new Vector3i(x + (i + 1) * roomSize, y + m,
                                     z + j * roomSize + k),
                        relativePos);
                    world
                        .getBlockAt(x + (i + 1) * roomSize, y + m,
                                    z + j * roomSize + k)
                        .setType(mat, false);
                  }
                  if (j == 0 || maze[i][j - 1] == GenerationRoomType.VOID) {
                    Material mat = getWallDungeonBlock(
                        new Vector3i(x + i * roomSize + k, y + m,
                                     z + j * roomSize - 1),
                        relativePos);
                    world
                        .getBlockAt(x + i * roomSize + k, y + m,
                                    z + j * roomSize - 1)
                        .setType(mat, false);
                  }
                  if (j == gridSize - 1 ||
                      maze[i][j + 1] == GenerationRoomType.VOID) {
                    Material mat = getWallDungeonBlock(
                        new Vector3i(x + i * roomSize + k, y + m,
                                     z + (j + 1) * roomSize),
                        relativePos);
                    world
                        .getBlockAt(x + i * roomSize + k, y + m,
                                    z + (j + 1) * roomSize)
                        .setType(mat, false);
                  }
                }
              }
            }

            public void spawnBarriers(GenerationRoomType[][] maze, Location loc,
                                      int i, int j, Material toReplace,
                                      Material material) {
              int roomSize = level.getRoomSize(),
                  roomHeight = level.getRoomHeight(), gridSize = maze.length;
              int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
              World world = loc.getWorld();
              assert world != null;

              for (int k = 0; k < roomSize; k++) {
                for (int m = 0; m < roomHeight; m++) {
                  Block block;
                  if (!(i == 0 || maze[i - 1][j] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + i * roomSize - 1, y + m,
                                             z + j * roomSize + k);
                    if (block.getType().equals(toReplace))
                      block.setType(material, false);
                  }
                  if (!(i == gridSize - 1 ||
                        maze[i + 1][j] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + (i + 1) * roomSize, y + m,
                                             z + j * roomSize + k);
                    if (block.getType().equals(toReplace))
                      block.setType(material, false);
                  }
                  if (!(j == 0 || maze[i][j - 1] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + i * roomSize + k, y + m,
                                             z + j * roomSize - 1);
                    if (block.getType().equals(toReplace))
                      block.setType(material, false);
                  }
                  if (!(j == gridSize - 1 ||
                        maze[i][j + 1] == GenerationRoomType.VOID)) {
                    block = world.getBlockAt(x + i * roomSize + k, y + m,
                                             z + (j + 1) * roomSize);
                    if (block.getType().equals(toReplace))
                      block.setType(material, false);
                  }
                }
              }
            }

            public Level getLevel() { return level; }

            public PerlinNoiseGenerator getNoiseGenerator() {
              return noiseGenerator;
            }

            public enum GenerationRoomType {
              VOID,
              START,
              END,
              ROOM,
              BRANCH,
              TUNNEL
            }

            public static class MazeMove {
              public int x;
              public int y;

              public MazeMove(int x, int y) {
                this.x = x;
                this.y = y;
              }
            }

            public record GenerationInfo(
                Vector3i startPos, Vector3i endPos,
                DungeonGenerator.GenerationRoomType[][] maze) {}
  }
