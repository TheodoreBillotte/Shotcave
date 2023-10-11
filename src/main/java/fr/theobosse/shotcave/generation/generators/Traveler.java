package fr.theobosse.shotcave.generation.generators;

import fr.theobosse.shotcave.api.generation.Generator;
import fr.theobosse.shotcave.generation.DungeonGenerator;
import fr.theobosse.shotcave.generation.Level;
import org.bukkit.util.Vector;
import org.joml.Vector2i;
import org.joml.Vector3i;

import java.util.Random;
import java.util.Stack;

public class Traveler implements Generator {

    private final DungeonGenerator generator;
    private final Level level;

    public Traveler(DungeonGenerator generator) {
        this.level = generator.getLevel();
        this.generator = generator;
    }

    @Override
    public MazeInfo generateMaze(DungeonGenerator.GenerationRoomType[][] maze, Vector3i start, Random random) {
        int x = start.x, z = start.z, i = 0;
        Vector2i mov = new Vector2i(1, 0);
        Vector3i end = new Vector3i(0, 0, 0);
        Stack<DungeonGenerator.MazeMove> stack = new Stack<>();

        while (i < level.getDungeonRooms()) {
            maze[x][z] = (i == 0) ? DungeonGenerator.GenerationRoomType.START : DungeonGenerator.GenerationRoomType.ROOM;

            if (!findValidMove(maze, mov, x, z, false)) {
                if (stack.empty()) {
                    break;
                } else {
                    DungeonGenerator.MazeMove move = stack.pop();
                    maze[x][z] = DungeonGenerator.GenerationRoomType.VOID;
                    x = move.x;
                    z = move.y;
                }
            } else {
                stack.push(new DungeonGenerator.MazeMove(x, z));
                x += mov.x;
                z += mov.y;
                i++;
                if (i == level.getDungeonRooms()) {
                    maze[x][z] = DungeonGenerator.GenerationRoomType.END;
                    end.x = x;
                    end.y = start.y;
                    end.z = z;
                }
            }
        }

        for (DungeonGenerator.MazeMove move : stack) {
            int rnd = generator.getRandom().nextInt(100);
            if (rnd < 100 - level.getBranchSpawnChance()) continue;
            x = move.x;
            z = move.y;
            if (maze[x][z] == DungeonGenerator.GenerationRoomType.ROOM)
                generateBranch(maze, x, z);
        }
        return new MazeInfo(end, start, 0, null, maze, new Vector(0, 0, 0));
    }

    private void generateBranch(DungeonGenerator.GenerationRoomType[][] maze, int x, int y) {
        Vector2i mov = new Vector2i(1, 0);
        int newX, newY;

        for (int i = 0; i < level.getBranchSize(); i++) {
            if (!findValidMove(maze, mov, x, y, true))
                return;
            newX = x + mov.x;
            newY = y + mov.y;
            maze[newX][newY] = DungeonGenerator.GenerationRoomType.BRANCH;
            x = newX;
            y = newY;
        }
    }

    private boolean findValidMove(DungeonGenerator.GenerationRoomType[][] maze, Vector2i mov, int x, int y, boolean isBranch) {
        if (isBranch)
            generator.findNewBranchDir(mov);
        else
            generator.findNewDir(mov);

        int newX = x + mov.x;
        int newY = y + mov.y;

        for (int i = 0; i < 3; i++) {
            if (newX < 0 || newX >= maze.length || newY < 0 || newY >= maze.length || maze[newX][newY] != DungeonGenerator.GenerationRoomType.VOID) {
                generator.rotateRight(mov);
                newX = x + mov.x;
                newY = y + mov.y;
            } else return true;
        }
        return false;
    }
}
