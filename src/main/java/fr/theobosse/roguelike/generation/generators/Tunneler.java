package fr.theobosse.roguelike.generation.generators;

import fr.theobosse.roguelike.generation.DungeonGenerator;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.tools.GameMath;
import fr.theobosse.roguelike.tools.Recti;
import org.bukkit.Axis;
import org.joml.Vector2i;
import org.joml.Vector3i;

/**
 * Implementation of a Binary Space Partition dungeon
 */
public class Tunneler implements Generator {
    private final Level level;
    private final DungeonGenerator generator;

    private int depth = 4;

    private double minRoomMult = 0.2;
    private double maxRoomMult = 0.8;
    private int minRoomSize = 4;
    private int maxRoomSize = 10;

    public Tunneler(DungeonGenerator generator) {
        this.level = generator.getLevel();
        this.generator = generator;
    }

    @Override
    public Vector3i generateMaze(DungeonGenerator.GenerationRoomType[][] maze, Vector3i start) {
        int width = maze.length;
        int height = maze.length;

        Node tree = newBSP(new Recti(0, 0, width-1, width-1), this.depth);
        this.writeTunnels(tree, maze);
        this.writeRooms(tree, maze);

        Vector2i end2d = tree.rightMostChild().midPoint();
        return new Vector3i(end2d.x, end2d.y, start.z);
    }

    private void writeTunnels(Node tree, DungeonGenerator.GenerationRoomType[][] maze) {
        if (tree.isLeaf()) {
            return;
        }
        writeRect(maze, tree.leftChild.midX(), tree.leftChild.midY(), tree.rightChild.midX(), tree.rightChild.midY(), DungeonGenerator.GenerationRoomType.TUNNEL);
        writeTunnels(tree.leftChild, maze);
        writeTunnels(tree.rightChild, maze);
    }

    private void writeRooms(Node tree, DungeonGenerator.GenerationRoomType[][] maze) {
        if (tree == null) {
            return;
        }

        if (!tree.isLeaf()) {
            writeRooms(tree.leftChild, maze);
            writeRooms(tree.rightChild, maze);
        }

        Recti rect = new Recti(-1, -1, -1, -1);

        int iterations = 10;
        while (! (rect.isPointIn(tree.midX(), tree.midY())) && iterations > 0) {
            if (rect.width() <= 2) {

            }
            int treeW = tree.rect.width() - 2;
            int treeH = tree.rect.height() - 2;
            int w = GameMath.randint(Math.min(minRoomSize, treeW), Math.min(maxRoomSize, treeW));
            int h = GameMath.randint(Math.min(minRoomSize, treeH), Math.min(maxRoomSize, treeH));
            int x = tree.rect.getX() + GameMath.randint(0, treeW - w);
            int y = tree.rect.getY() + GameMath.randint(0, treeH - h);

            rect = new Recti(x, y, w, h);

            iterations--;
        }

        this.writeRect(maze, rect.getX(), rect.getY(), rect.getB().x, rect.getB().y, DungeonGenerator.GenerationRoomType.ROOM);
    }

    private void writeRect(DungeonGenerator.GenerationRoomType[][] maze, int ax, int ay, int bx, int by, DungeonGenerator.GenerationRoomType value) {
        for (int ix = ax; ix <= bx; ix++) {
            for (int iy = ay; iy <= by; iy++) {
                maze[ix][iy] = value;
            }
        }
    }

    private Node newBSP(Recti rect, int depth) {
        if (depth == 0) {
            return null;
        }

        Axis axis = (GameMath.randint(0, 1) == 0) ? Axis.X : Axis.Y;

        Node leftChild;
        Node rightChild;
        // Split nodes
        if (axis == Axis.X) {
            int r = GameMath.randint((int) (rect.getX() + rect.width()*minRoomMult), (int) (rect.getX() + rect.width()*maxRoomMult));
            r = GameMath.clamp(r, rect.getA().x + 1, rect.getB().x - 1);

            leftChild  = newBSP(Recti.fromBounds(rect.getX(), rect.getY(), r,            rect.getB().y), depth-1);
            rightChild = newBSP(Recti.fromBounds(r + 1,   rect.getY(), rect.getB().x, rect.getB().y), depth-1);

        } else {
            int r = GameMath.randint((int) (rect.getY() + rect.height()*minRoomMult), (int) (rect.getY() + rect.height()*maxRoomMult));
            r = GameMath.clamp(r, rect.getA().y + 1, rect.getB().y - 1);

            leftChild  = newBSP(Recti.fromBounds(rect.getX(), rect.getY(), rect.getB().x, r), depth-1);
            rightChild = newBSP(Recti.fromBounds(rect.getX(), r + 1,   rect.getB().x, rect.getB().y), depth-1);

        }

        return new Node(leftChild, rightChild, axis, rect);
    }

    class Node {
        private Node leftChild;
        private Node rightChild;
        private Axis axis;
        private Recti rect;
        public Node(Node leftChild, Node rightChild, Axis axis, Recti rect) {
            this.leftChild = leftChild;
            this.rightChild = rightChild;
            this.axis = axis;
            this.rect = rect;
        }

        public boolean isLeaf() {
            return leftChild == null && rightChild == null;
        }

        public int midX() {
            return rect.getX() + (rect.width() / 2);
        }
        public int midY() {
            return rect.getY() + (rect.height() / 2);
        }
        public Vector2i midPoint() {
            return new Vector2i(midX(), midY());
        }

        public Node leftMostChild() {
            if (this.isLeaf())
                return this;
            return this.leftChild.leftMostChild();
        }
        public Node rightMostChild() {
            if (this.isLeaf())
                return this;
            return this.rightChild.rightMostChild();
        }
    }
}
