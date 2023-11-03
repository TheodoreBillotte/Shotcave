package fr.theobosse.shotcave.generation.generators;

import fr.theobosse.shotcave.api.generation.MazeInfo;
import fr.theobosse.shotcave.api.generation.generator.Generator;
import fr.theobosse.shotcave.api.generation.generator.IDungeonGenerator;
import fr.theobosse.shotcave.api.generation.generator.MazeMove;
import fr.theobosse.shotcave.api.generation.rooms.GenerationRoomType;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;


public class Snake extends Generator {

    private final IDungeonGenerator generator;
    private final Random random;

    public Snake(IDungeonGenerator generator) {
        super(generator);
        this.generator = generator;
        this.random = generator.getRandom();
    }

    public MazeInfo generateMaze(GenerationRoomType[][] maze, Vector3i start) {
        int x = start.x / generator.getRoomSize(), z = start.z / generator.getRoomSize(), i;
        Vector2i mov = new Vector2i(1, 0);
        Vector3i end = new Vector3i(0, 0, 0);
        Stack<MazeMove> stack = new Stack<>();
        Stack<MazeMove> branchesStack = new Stack<>();
        boolean[][] traveledMap = new boolean[maze.length][maze.length];

        for (i = 0; i < traveledMap.length; i++) {
            for (int j = 0; j < traveledMap.length; j++) {
                traveledMap[i][j] = false;
            }
        }

        int roomsToGenerate = generator.getDungeonRooms() / (generator.getMainWidth() * generator.getMainWidth());
        i = 0;
        while (i < roomsToGenerate) {
            for (int ix = 0; ix < generator.getMainWidth(); ix++) {
                for (int iz = 0; iz < generator.getMainWidth(); iz++) {
                    if (maze[x + ix][z + iz] == GenerationRoomType.VOID)
                        maze[x + ix][z + iz] = (i + ix + iz == 0) ? GenerationRoomType.START : GenerationRoomType.ROOM;
                    traveledMap[x + ix][z + iz] = true;
                }
            }

            if (!findValidMove(traveledMap, maze, mov, x, z, false, false)) {
                if (stack.empty()) {
                    break;
                } else {
                    for (int ix = 0; ix < generator.getMainWidth(); ix++)
                        for (int iz = 0; iz < generator.getMainWidth(); iz++)
                            maze[x + ix][z + iz] = GenerationRoomType.VOID;

                    MazeMove move = stack.pop();
                    x = move.x;
                    z = move.y;
                    i--;
                }
            } else {
                stack.push(new MazeMove(x, z));
                for (int ix = 0; ix < generator.getMainWidth(); ix++) {
                    for (int iz = 0; iz < generator.getMainWidth(); iz++) {
                        branchesStack.push(new MazeMove(x + ix, z + iz));
                    }
                }

                if (i == roomsToGenerate - 1) {
                    maze[x][z] = GenerationRoomType.END;
                    end.x = x;
                    end.y = start.y;
                    end.z = z;
                }
                x += mov.x * generator.getMainWidth();
                z += mov.y * generator.getMainWidth();
                i++;
            }
        }

        List<MazeMove> nextBranchesStack = new ArrayList<>();
        int treasures = 0;

        for (int j = 0; j < generator.getBranchDepth(); j++) {
            for (MazeMove move : branchesStack) {
                int rnd = random.nextInt(100);
                if (rnd < 100 - generator.getBranchSpawnChance()) continue;
                boolean isTreasure = random.nextInt(100) < generator.getTreasureSpawnChance();
                x = move.x;
                z = move.y;
                List<MazeMove> branches = generateBranch(traveledMap, maze, x, z, isTreasure);
                if (maze[x][z] == GenerationRoomType.ROOM) {
                    treasures += isTreasure && branches != null ? 1 : 0;
                    if (branches != null && !isTreasure)
                        nextBranchesStack.addAll(branches);
                }
            }
            branchesStack.clear();
            branchesStack.addAll(nextBranchesStack);
            nextBranchesStack.clear();
        }

        end.x *= generator.getRoomSize();
        end.z *= generator.getRoomSize();
        return new MazeInfo(end, start, treasures, traveledMap, maze, new Vector(0, 0, 0));
    }

    private List<MazeMove> generateBranch(boolean[][] traveledMap, GenerationRoomType[][] maze, int x, int y, boolean isTreasure) {
        Vector2i mov = new Vector2i(1, 0);
        int newX, newY;
        MazeMove lastPos = new MazeMove(x, y);
        ArrayList<MazeMove> branch = new ArrayList<>();

        for (int i = 0; i < generator.getBranchSize(); i++) {
            if (!findValidMove(traveledMap, maze, mov, x, y, true, isTreasure)) {
                if (i == 0) return null;
                if (isTreasure)
                    maze[lastPos.x][lastPos.y] = GenerationRoomType.TREASURE;
                if (i == 1)
                    maze[lastPos.x][lastPos.y] = GenerationRoomType.BRANCH;
                return branch;
            }

            newX = x + mov.x;
            newY = y + mov.y;
            for (int ix = 0; ix < generator.getPathWidth(false); ix++) {
                for (int iy = 0; iy < generator.getPathWidth(false); iy++) {
                    if (newX + ix < 0 || newX + ix >= maze.length || newY + iy < 0 || newY + iy >= maze.length)
                        continue;
                    if (maze[newX + ix][newY + iy] == GenerationRoomType.VOID) {
                        maze[newX + ix][newY + iy] = getBranchType((i + ix + iy), isTreasure);
                        branch.add(new MazeMove(newX + ix, newY + iy));
                    }
                    traveledMap[newX + ix][newY + iy] = true;
                }
            }
            x = newX + mov.x * (generator.getPathWidth(false) - 1);
            y = newY + mov.y * (generator.getPathWidth(false) - 1);
            lastPos.x = x;
            lastPos.y = y;
        }
        return branch;
    }

    private GenerationRoomType getBranchType(int i, boolean isTreasure) {
        return isTreasure && i == 0 ? GenerationRoomType.DOOR :
                isTreasure && i == (generator.getBranchSize() - 1) ?
                        GenerationRoomType.TREASURE : isTreasure ?
                        GenerationRoomType.TREASURE_TUNNEL : GenerationRoomType.BRANCH;
    }

    private boolean findValidMove(boolean[][] traveledMap, GenerationRoomType[][] maze, Vector2i mov, int x, int y, boolean isBranch, boolean isTreasure) {
        if (isBranch)
            generator.findNewBranchDir(mov);
        else
            generator.findNewDir(mov);

        int newX = x + mov.x * generator.getPathWidth(!isBranch);
        int newY = y + mov.y * generator.getPathWidth(!isBranch);

        for (int i = 0; i < 4; i++) {
            if (!isValidPos(traveledMap, maze, newX, newY, mov, isBranch, isTreasure)) {
                generator.rotateRight(mov);
                newX = x + mov.x * generator.getPathWidth(!isBranch);
                newY = y + mov.y * generator.getPathWidth(!isBranch);
            } else return true;
        }
        return false;
    }

    private boolean canCollide(boolean isBranch, boolean isTreasure) {
        return (isBranch ? generator.isBranchCollision() : generator.isMainCollision()) && !isTreasure;
    }

    private boolean isTreasure(GenerationRoomType type) {
        return type == GenerationRoomType.TREASURE || type == GenerationRoomType.TREASURE_TUNNEL || type == GenerationRoomType.DOOR;
    }

    private boolean isValidPos(boolean[][] traveledMap, GenerationRoomType[][] maze, int x, int y, Vector2i mov, boolean isBranch, boolean isTreasure) {
        if (x < 0 || x >= maze.length || y < 0 || y >= maze[0].length)
            return false;

        int pathWidth = generator.getPathWidth(!isBranch);
        for (int ix = -1; ix <= 1; ix++) {
            for (int iy = -1; iy <= 1; iy++) {
                for (int i = 0; i < pathWidth; i++) {
                    for (int j = 0; j < pathWidth; j++) {
                        if ((ix != 0 && iy != 0) || (ix == -mov.x && iy == -mov.y) ||
                                x + ix * pathWidth + i < 0 || x + ix * pathWidth + i >= maze.length ||
                                y + iy * pathWidth + j < 0 || y + iy * pathWidth + j >= maze[0].length)
                            continue;
                        boolean isTravelled = traveledMap[x + ix * pathWidth + i][y + iy * pathWidth + j];
                        GenerationRoomType type = maze[x + ix * pathWidth + i][y + iy * pathWidth + j];

                        if (isTreasure(type) || (!canCollide(isBranch, isTreasure) && isTravelled))
                            return false;
                    }
                }
            }
        }
        for (int i = 0; i < generator.getPathWidth(!isBranch); i++)
            for (int j = 0; j < generator.getPathWidth(!isBranch); j++)
                if (x + i < 0 || x + i >= maze.length || y + j < 0 || y + j >= maze[0].length)
                    return false;
        return true;
    }
}
