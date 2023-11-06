package fr.theobosse.shotcave.generation.generators;

import fr.theobosse.shotcave.api.generation.BossRoomInfo;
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
        BossRoomInfo bossRoomInfo = null;
        boolean[][] traveledMap = new boolean[maze.length][maze.length];
        int roomsToGenerate = generator.getDungeonRooms();
        boolean justBacktracked = false;

        for (i = 0; i < traveledMap.length; i++) {
            for (int j = 0; j < traveledMap.length; j++) {
                traveledMap[i][j] = false;
                maze[i][j] = GenerationRoomType.VOID;
            }
        }

        i = 0;
        // Generate the first cluster because the next rooms will be generated from it
        for (int iz = 0; iz < generator.getMainWidth(); iz++) {
            for (int ix = 0; ix < generator.getMainWidth(); ix++) {
                maze[z + iz][x + ix] = iz + ix == 0 ? GenerationRoomType.START : GenerationRoomType.ROOM;
                traveledMap[z + iz][x + ix] = true;
                i++;
            }
        }

        while (i < roomsToGenerate) {
            if (isNoValidMove(traveledMap, maze, mov, x, z, false, false)) {
                if (stack.empty()) {
                    break;
                } else {
                    // BACKTRACK
                    for (int ix = 0; ix < generator.getMainWidth(); ix++) {
                        for (int iz = 0; iz < generator.getMainWidth(); iz++) {
                            maze[z + iz][x + ix] = GenerationRoomType.VOID;
                            i--;
                        }
                    }

                    MazeMove move = stack.pop();
                    x = move.x;
                    z = move.y;
                    justBacktracked = true;
                    continue;
                }
            }

            if (justBacktracked) {
                justBacktracked = false;
                stack.push(new MazeMove(x, z));
            }

            boolean isFinished = false;
            x += mov.x * generator.getMainWidth();
            z += mov.y * generator.getMainWidth();

            stack.push(new MazeMove(x, z));
            for (int ix = 0; ix < generator.getMainWidth(); ix++) {
                for (int iz = 0; iz < generator.getMainWidth(); iz++) {
                    if (maze[z + iz][x + ix] == GenerationRoomType.VOID)
                        maze[z + iz][x + ix] = GenerationRoomType.ROOM;

                    if (isFinalRoom(iz * generator.getMainWidth() + ix, i))
                        isFinished = true;

                    traveledMap[z + iz][x + ix] = true;
                    branchesStack.push(new MazeMove(x + ix, z + iz));
                    i++;
                }
            }

            if (isFinished) {
                bossRoomInfo = getBossRoomPos(maze, x, z);
                int offset = generator.getBossRoomSize() / 2;
                if (bossRoomInfo != null) {
                    spawnBossRoom(maze, bossRoomInfo.pos());
                    end.x = bossRoomInfo.pos().x + offset;
                    end.y = start.y;
                    end.z = bossRoomInfo.pos().y + offset;
                    break;
                }

                // BACKTRACK
                System.out.println("BACKTRACK");
                stack.pop();
                for (int ix = 0; ix < generator.getMainWidth(); ix++) {
                    for (int iz = 0; iz < generator.getMainWidth(); iz++) {
                        maze[z + iz][x + ix] = GenerationRoomType.VOID;
                        i--;
                    }
                }

                MazeMove pm = stack.pop();
                x = pm.x;
                z = pm.y;
                justBacktracked = true;
            }
        }

        Stack<MazeMove> nextBranchesStack = new Stack<>();
        int treasures = 0;

        for (int depth = 0; depth < generator.getBranchDepth(); depth++) {
            for (MazeMove move : branchesStack) {
                int rnd = random.nextInt(100);
                if (rnd < 100 - generator.getBranchSpawnChance()) continue;

                boolean isTreasure = random.nextInt(100) < generator.getTreasureSpawnChance();
                x = move.x;
                z = move.y;

                if (maze[z][x] == GenerationRoomType.ROOM) {
                    List<MazeMove> branches = generateBranch(traveledMap, maze, x, z, isTreasure);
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
        return new MazeInfo(end, start, treasures, traveledMap, maze, new Vector(0, 0, 0), bossRoomInfo);
    }

    private void spawnBossRoom(GenerationRoomType[][] maze, Vector2i bossRoomPos) {
        for (int i = 0; i < generator.getBossRoomSize(); i++) {
            for (int j = 0; j < generator.getBossRoomSize(); j++) {
                maze[bossRoomPos.y + j][bossRoomPos.x + i] = GenerationRoomType.END;
            }
        }
    }

    private boolean isFinalRoom(int clusterPos, int i) {
        return clusterPos == 0 && i >= generator.getDungeonRooms() - generator.getMainWidth() * generator.getMainWidth();
    }

    private BossRoomInfo getBossRoomPos(GenerationRoomType[][] maze, int x, int z) {
        for (int ix = 0; ix < generator.getMainWidth(); ix++) {
            for (int iz = 0; iz < generator.getMainWidth(); iz++) {
                for (int dir = 0; dir < 4; dir++) {
                    Vector2i mov = getDirOffset(dir);
                    if (canSpawnBossRoom(maze, x + mov.x + ix, z + mov.y + iz))
                        return new BossRoomInfo(new Vector2i(x + mov.x + ix, z + mov.y + iz), dir);
                }
            }
        }
        return null;
    }

    private boolean canSpawnBossRoom(GenerationRoomType[][] maze, int x, int z) {
        for (int j = 0; j < generator.getBossRoomSize(); j++) {
            for (int i = 0; i < generator.getBossRoomSize(); i++) {
                if (isNotInMaze(maze, x + i, z + j) || maze[z + j][x + i] != GenerationRoomType.VOID)
                    return false;
            }
        }
        return true;
    }

    private Vector2i getDirOffset(int dir) {
        int roomOffset = generator.getBossRoomSize() / 2;
        int roomSize = generator.getBossRoomSize();

        return switch (dir) {
            case 0 -> new Vector2i(-roomOffset, -roomSize);
            case 1 -> new Vector2i(1, -roomOffset);
            case 2 -> new Vector2i(-roomOffset, 1);
            case 3 -> new Vector2i(-roomSize, -roomOffset);
            default -> null;
        };
    }

    private boolean isNotInMaze(GenerationRoomType[][] maze, int x, int z) {
        return !(x >= 0 && x < maze.length && z >= 0 && z < maze.length);
    }

    private List<MazeMove> generateBranch(boolean[][] traveledMap, GenerationRoomType[][] maze, int x, int y, boolean isTreasure) {
        Vector2i mov = new Vector2i(1, 0);
        int newX, newY;
        MazeMove lastPos = new MazeMove(x, y);
        ArrayList<MazeMove> branch = new ArrayList<>();

        for (int i = 0; i < generator.getBranchSize(); i++) {
            if (isNoValidMove(traveledMap, maze, mov, x, y, true, isTreasure)) {
                if (i == 0) return null;
                if (isTreasure)
                    maze[lastPos.y][lastPos.x] = GenerationRoomType.TREASURE;
                if (i == 1)
                    maze[lastPos.y][lastPos.x] = GenerationRoomType.BRANCH;
                return branch;
            }

            newX = x + mov.x;
            newY = y + mov.y;
            for (int ix = 0; ix < generator.getBranchWidth(); ix++) {
                for (int iy = 0; iy < generator.getBranchWidth(); iy++) {
                    if (isNotInMaze(maze, newX + ix, newY + iy))
                        continue;
                    if (maze[newY + iy][newX + ix] == GenerationRoomType.VOID) {
                        maze[newY + iy][newX + ix] = getBranchType((i + ix + iy), isTreasure);
                        branch.add(new MazeMove(newX + ix, newY + iy));
                    }
                    traveledMap[newY + iy][newX + ix] = true;
                }
            }

            x = newX + mov.x * (generator.getBranchWidth() - 1);
            y = newY + mov.y * (generator.getBranchWidth() - 1);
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

    private boolean isNoValidMove(boolean[][] traveledMap, GenerationRoomType[][] maze, Vector2i mov, int x, int y, boolean isBranch, boolean isTreasure) {
        if (isBranch)
            generator.findNewBranchDir(mov);
        else
            generator.findNewDir(mov);

        int pathWidth = generator.getPathWidth(isBranch);
        int newX = x + mov.x * pathWidth;
        int newY = y + mov.y * pathWidth;

        for (int i = 0; i < 4; i++) {
            if (!isValidPos(traveledMap, maze, newX, newY, mov, isBranch, isTreasure)) {
                generator.rotateRight(mov);
                newX = x + mov.x * pathWidth;
                newY = y + mov.y * pathWidth;
            } else return false;
        }
        return true;
    }

    private boolean canCollide(boolean isBranch, boolean isTreasure) {
        return (isBranch ? generator.isBranchCollision() : generator.isMainCollision()) && !isTreasure;
    }

    private boolean isTreasure(GenerationRoomType type) {
        return type == GenerationRoomType.TREASURE || type == GenerationRoomType.TREASURE_TUNNEL || type == GenerationRoomType.DOOR;
    }

    private boolean isValidPos(boolean[][] traveledMap, GenerationRoomType[][] maze, int x, int y, Vector2i mov, boolean isBranch, boolean isTreasure) {
        if (isNotInMaze(maze, x, y))
            return false;

        int pathWidth = generator.getPathWidth(isBranch);
        for (int iy = -1; iy <= 1; iy++) {
            for (int ix = -1; ix <= 1; ix++) {
                for (int j = 0; j < pathWidth; j++) {
                    for (int i = 0; i < pathWidth; i++) {
                        boolean isNotInMaze = isNotInMaze(maze, x + ix * pathWidth + i, y + iy * pathWidth + j);
                        if (ix == 0 && iy == 0 && isNotInMaze)
                            return false;
                        if ((ix != 0 && iy != 0) || (ix == -mov.x && iy == -mov.y) || isNotInMaze)
                            continue;
                        boolean isTravelled = traveledMap[y + iy * pathWidth + j][x + ix * pathWidth + i];
                        GenerationRoomType type = maze[y + iy * pathWidth + j][x + ix * pathWidth + i];

                        if (isTreasure(type) || type == GenerationRoomType.END ||
                                (!canCollide(isBranch, isTreasure) && isTravelled))
                            return false;
                    }
                }
            }
        }
        for (int j = 0; j < pathWidth; j++)
            for (int i = 0; i < pathWidth; i++)
                if (isNotInMaze(maze, x + i, y + j))
                    return false;
        return true;
    }
}
