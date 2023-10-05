package fr.theobosse.roguelike.generation.generators;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.tools.TextUtil;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.util.Random;
import java.util.Stack;

public class Snake implements Generator {

    private final DungeonGenerator generator;
    private final Level level;

    public Snake(DungeonGenerator generator) {
        this.level = generator.getLevel();
        this.generator = generator;
    }

    @Override
    public MazeInfo generateMaze(DungeonGenerator.GenerationRoomType[][] maze, Vector3i start, Random random) {
        int x = start.x / level.getRoomSize(), z = start.z / level.getRoomSize(), i;
        Vector2i mov = new Vector2i(1, 0);
        Vector3i end = new Vector3i(0, 0, 0);
        Stack<DungeonGenerator.MazeMove> stack = new Stack<>();
        Stack<DungeonGenerator.MazeMove> branchesStack = new Stack<>();
        boolean[][] traveledMap = new boolean[maze.length][maze.length];

        for (i = 0; i < traveledMap.length; i++) {
            for (int j = 0; j < traveledMap.length; j++) {
                traveledMap[i][j] = false;
            }
        }

        DebugUtil.warning("Generating maze at " + TextUtil.vec3iToString(start) + " with size " + maze.length + "x" + maze.length + " and " + level.getDungeonRooms() + " rooms");

        int roomsToGenerate = level.getDungeonRooms() / (level.getMainWidth() * level.getMainWidth());
        i = 0;
        while (i < roomsToGenerate) {
            for (int ix = 0; ix < level.getMainWidth(); ix++) {
                for (int iz = 0; iz < level.getMainWidth(); iz++) {
                    maze[x + ix][z + iz] = (i + ix + iz == 0) ? DungeonGenerator.GenerationRoomType.START : DungeonGenerator.GenerationRoomType.ROOM;
                    traveledMap[x + ix][z + iz] = true;
                }
            }

            if (!findValidMove(traveledMap, maze, mov, x, z, false, random)) {
                if (stack.empty()) {
                    break;
                } else {
                    for (int ix = 0; ix < level.getMainWidth(); ix++)
                        for (int iz = 0; iz < level.getMainWidth(); iz++)
                            maze[x + ix][z + iz] = DungeonGenerator.GenerationRoomType.VOID;

                    DungeonGenerator.MazeMove move = stack.pop();
                    x = move.x;
                    z = move.y;
                    i--;
                }
            } else {
                stack.push(new DungeonGenerator.MazeMove(x, z));
                for (int ix = 0; ix < level.getMainWidth(); ix++) {
                    for (int iz = 0; iz < level.getMainWidth(); iz++) {
                        branchesStack.push(new DungeonGenerator.MazeMove(x + ix, z + iz));
                    }
                }
                if (i == roomsToGenerate - 1) {
                    maze[x][z] = DungeonGenerator.GenerationRoomType.END;
                    end.x = x;
                    end.y = start.y;
                    end.z = z;
                }
                x += mov.x * level.getMainWidth();
                z += mov.y * level.getMainWidth();
                i++;
            }
        }

        int treasures = 0;
        for (DungeonGenerator.MazeMove move : branchesStack) {
            int rnd = random.nextInt(100);
            if (rnd < 100 - level.getBranchSpawnChance()) continue;
            x = move.x;
            z = move.y;
            if (maze[x][z] == DungeonGenerator.GenerationRoomType.ROOM)
                treasures += Boolean.compare(generateBranch(traveledMap, maze, x, z, random), false);
        }
        end.x *= level.getRoomSize();
        end.z *= level.getRoomSize();
        return new MazeInfo(end, start, treasures, traveledMap, maze, new Vector(0, 0, 0));
    }

    private boolean generateBranch(boolean[][] traveledMap, DungeonGenerator.GenerationRoomType[][] maze, int x, int y, Random random) {
        Vector2i mov = new Vector2i(1, 0);
        int newX, newY;
        boolean isTreasure = random.nextInt(100) < level.getTreasureSpawnChance();
        DungeonGenerator.MazeMove lastPos = new DungeonGenerator.MazeMove(x, y);

        for (int i = 0; i < level.getBranchSize(); i++) {
            if (!findValidMove(traveledMap, maze, mov, x, y, true, random)) {
                if (i == 0) return false;
                if (isTreasure)
                    maze[lastPos.x][lastPos.y] = DungeonGenerator.GenerationRoomType.TREASURE;
                if (i == 1)
                    maze[lastPos.x][lastPos.y] = DungeonGenerator.GenerationRoomType.BRANCH;
                return isTreasure && i > 1;
            }
            newX = x + mov.x;
            newY = y + mov.y;
            for (int ix = 0; ix < level.getPathWidth(false); ix++) {
                for (int iy = 0; iy < level.getPathWidth(false); iy++) {
                    if (newX + ix < 0 || newX + ix >= maze.length || newY + iy < 0 || newY + iy >= maze.length)
                        continue;
                    maze[newX + ix][newY + iy] = isTreasure && (i + ix + iy) == 0 ? DungeonGenerator.GenerationRoomType.DOOR :
                            isTreasure && (i + ix + iy) == (level.getBranchSize() - 1) ?
                                    DungeonGenerator.GenerationRoomType.TREASURE : DungeonGenerator.GenerationRoomType.BRANCH;
                    traveledMap[newX + ix][newY + iy] = true;
                }
            }
            x = newX + mov.x * (level.getPathWidth(false) - 1);
            y = newY + mov.y * (level.getPathWidth(false) - 1);
            lastPos.x = x;
            lastPos.y = y;
        }
        return isTreasure;
    }

    private boolean findValidMove(boolean[][] traveledMap, DungeonGenerator.GenerationRoomType[][] maze, Vector2i mov, int x, int y, boolean isBranch, Random random) {
        if (isBranch)
            generator.findNewBranchDir(mov);
        else
            generator.findNewDir(mov);

        int newX = x + mov.x * level.getPathWidth(!isBranch);
        int newY = y + mov.y * level.getPathWidth(!isBranch);

        for (int i = 0; i < 3; i++) {
            if (!isValidPos(traveledMap, maze, newX, newY, mov, isBranch)) {
                generator.rotateRight(mov);
                newX = x + mov.x * level.getPathWidth(!isBranch);
                newY = y + mov.y * level.getPathWidth(!isBranch);
            } else return true;
        }
        return false;
    }

    private boolean isValidPos(boolean[][] traveledMap, DungeonGenerator.GenerationRoomType[][] maze, int x, int y, Vector2i mov, boolean isBranch) {
        if (x < 0 || x >= maze.length || y < 0 || y >= maze[0].length)
            return false;
        int pathWidth = level.getPathWidth(!isBranch);
        for (int ix = -1; ix <= 1; ix++) {
            for (int iy = -1; iy <= 1; iy++) {
                for (int i = 0; i < pathWidth; i++) {
                    for (int j = 0; j < pathWidth; j++) {
                        if ((ix != 0 && iy != 0) || (ix == -mov.x && iy == -mov.y) ||
                                x + ix * pathWidth + i < 0 || x + ix * pathWidth + i >= maze.length ||
                                y + iy * pathWidth + j < 0 || y + iy * pathWidth + j >= maze[0].length)
                            continue;
                        if (traveledMap[x + ix * pathWidth + i][y + iy * pathWidth + j])
                            return false;
                    }
                }
            }
        }
        for (int i = 0; i < level.getPathWidth(!isBranch); i++)
            for (int j = 0; j < level.getPathWidth(!isBranch); j++)
                if (x + i < 0 || x + i >= maze.length || y + j < 0 || y + j >= maze[0].length)
                    return false;
        return true;
    }
}