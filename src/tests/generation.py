import math
import random

MAZE_SIZE = 50
maze = [[0 for _ in range(MAZE_SIZE)] for _ in range(MAZE_SIZE)]
MAX_LEN = 250
ROOM_SIZE = 8


def generate_maze(maze):
    """

    :param maze: 

    """
    x, y, dir, i = 0, 0, 0, 0
    all_dirs = [0, math.pi / 2, -math.pi / 2]
    stack = []

    while i < MAX_LEN:
        maze[x][y] = 1 if i == 0 else 2 if i == MAX_LEN - 1 else 3
        new_dir = find_new_dir()
        next_x = x + int(math.cos(dir + all_dirs[new_dir]))
        next_y = y + int(math.sin(dir + all_dirs[new_dir]))
        for j in range(3):
            if (
                next_x < 0
                or next_x >= MAZE_SIZE
                or next_y < 0
                or next_y >= MAZE_SIZE
                or maze[next_x][next_y] == 1
            ):
                new_dir -= 1
                next_x = x + int(math.cos(dir + all_dirs[new_dir]))
                next_y = y + int(math.sin(dir + all_dirs[new_dir]))
            else:
                break
        if (
            next_x < 0
            or next_x >= MAZE_SIZE
            or next_y < 0
            or next_y >= MAZE_SIZE
            or maze[next_x][next_y] == 1
        ):
            if len(stack) == 0:
                break
            else:
                x, y, dir = stack.pop()
        else:
            stack.append((x, y, dir))
            x, y = next_x, next_y
            dir += all_dirs[new_dir]
            i += 1

    for move in stack:
        rnd = random.randint(0, 10)
        if rnd < 9:
            continue
        x, y, dir = move
        if maze[x][y] == 3:
            gen_branch(x, y, dir)

    dungeon = [
        [0 for _ in range(MAZE_SIZE * ROOM_SIZE)] for _ in range(MAZE_SIZE * ROOM_SIZE)
    ]
    for i in range(MAZE_SIZE):
        for j in range(MAZE_SIZE):
            for k in range(ROOM_SIZE):
                for l in range(ROOM_SIZE):
                    dungeon[i * ROOM_SIZE + k][j * ROOM_SIZE + l] = maze[i][j]
    return dungeon


def gen_branch(x, y, dir):
    """

    :param x: 
    :param y: 
    :param dir: 

    """
    all_dirs = [0, math.pi / 2, -math.pi / 2]
    new_dir = find_new_dir()
    next_x = x + int(math.cos(dir + all_dirs[new_dir]))
    next_y = y + int(math.sin(dir + all_dirs[new_dir]))
    for j in range(3):
        if (
            next_x < 0
            or next_x >= MAZE_SIZE
            or next_y < 0
            or next_y >= MAZE_SIZE
            or maze[next_x][next_y] == 1
        ):
            new_dir -= 1
            next_x = x + int(math.cos(dir + all_dirs[new_dir]))
            next_y = y + int(math.sin(dir + all_dirs[new_dir]))
        else:
            break

    for i in range(5):
        if (
            next_x < 0
            or next_x >= MAZE_SIZE
            or next_y < 0
            or next_y >= MAZE_SIZE
            or maze[next_x][next_y] != 0
        ):
            break
        maze[next_x][next_y] = 3
        x = next_x
        y = next_y
        next_x = x + int(math.cos(dir + all_dirs[new_dir]))
        next_y = y + int(math.sin(dir + all_dirs[new_dir]))


def find_new_dir():
    """ """
    rnd = random.randint(0, 10)
    if rnd < 7:
        return 0
    elif rnd < 9:
        return 1
    else:
        return 2


def print_dungeon(dungeon):
    """

    :param dungeon: 

    """
    for i in range(MAZE_SIZE * ROOM_SIZE):
        for j in range(MAZE_SIZE * ROOM_SIZE):
            print([".", "E", "S", "X"][dungeon[i][j]], end="")
        print()


def print_maze(maze):
    """

    :param maze: 

    """
    for i in range(MAZE_SIZE):
        for j in range(MAZE_SIZE):
            print([".", "E", "S", "X"][maze[i][j]], end="")
        print()


dungeon = generate_maze(maze)
print_maze(maze)
