package fr.theobosse.shotcave.command;

import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import fr.theobosse.shotcave.Shotcave;
import fr.theobosse.shotcave.api.generation.generator.IDungeonGenerator;
import fr.theobosse.shotcave.api.generation.rooms.RoomType;
import fr.theobosse.shotcave.generation.Level;
import fr.theobosse.shotcave.generation.Room;
import fr.theobosse.shotcave.tool.Configs;
import fr.theobosse.shotcave.tool.GameUtil;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3i;

import java.io.File;
import java.util.*;

public class RoomCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cCommand must be run from a player!");
            return true;
        }

        if (!Shotcave.instance.getServer().getPluginManager().isPluginEnabled("WorldEdit")) {
            sender.sendMessage("§cYou need to install WorldEdit to use this command!");
            return true;
        }

        if (args.length < 4 || args.length > 5) {
            sender.sendMessage("§cFormat: /room <dungeon> <group_name> <room_type> <room_name> or /room <dungeon> <group_name> ALL <x_offset> <z_offset>");
            return true;
        }

        Level level = Level.getLevel(args[0]);
        if (level == null) {
            sender.sendMessage("§cThe entered dungeon was not found!");
            return true;
        }

        try {
            if (args.length == 4)
                saveRoom(player, level, args);
            else saveAllRooms(player, level, args);
        } catch (Exception e) {
            sender.sendMessage("§cAn error has occurred while saving the room:");
            sender.sendMessage("§c" + e.getMessage());
        }
        return true;
    }

    public void saveRoom(Player player, Level level, String[] args) {
        RoomType type;
        String groupName = args[1];
        IDungeonGenerator generator = level.getGenerator();
        try {
            type = RoomType.valueOf(args[2].toUpperCase());
        } catch (IllegalArgumentException e) {
            player.sendMessage("§cThe entered room type was not found."); // Le type de salle entré n'a pas été trouvé
            return;
        }

        String roomName = args[3];
        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
            player.sendMessage("§cYou do not have a WorldEdit session. Please select an area.");
            return;
        }

        try {
            Region region = session.getRegionSelector(session.getSelectionWorld()).getRegion();
            BlockVector3 dist = region.getMaximumPoint().subtract(region.getMinimumPoint()).add(1, 1, 1);

            int roomHeight = generator.getRoomHeight();
            int roomSize = generator.getRoomSize();
            if (type == RoomType.BOSS_CLOSED || type == RoomType.BOSS_OPEN)
                roomSize *= generator.getBossRoomSize();

            if (type != RoomType.LOBBY && (dist.getBlockX() != roomSize || dist.getBlockY() != roomHeight || dist.getBlockZ() != roomSize)) {
                player.sendMessage("§cThe selection size must be " + roomSize + "x" + roomHeight + "x" + roomSize + "!");
                player.sendMessage("§cYou have selected a size of " + dist.getBlockX() + "x" + dist.getBlockY() + "x" + dist.getBlockZ() + "!");
                return;
            }

            Location minPos = new Location(player.getWorld(),
                    region.getMinimumPoint().getBlockX(),
                    region.getMinimumPoint().getBlockY(),
                    region.getMinimumPoint().getBlockZ());
            Vector3i size = new Vector3i(dist.getBlockX(), dist.getBlockY(), dist.getBlockZ());

            new Room(size, groupName, roomName, minPos, type);
            player.sendMessage("§aThe room was created!");
        } catch (Exception e) {
            player.sendMessage("§cAn error has occurred while obtaining the selection:");
            player.sendMessage("§c" + e.getMessage());
        }
    }

    private void saveAllRooms(Player player, Level level, String[] args) {
        String groupName = args[1];
        if (!args[2].equalsIgnoreCase("ALL")) {
            player.sendMessage("§cThe entered room type is not ALL!");
            return;
        }

        RoomType[] types = {RoomType.OPEN_SPACE, RoomType.ONE_WALL, RoomType.CORNER, RoomType.TUNNEL, RoomType.DEAD_END};

        int x_offset;
        int z_offset;

        try {
            x_offset = Integer.parseInt(args[3]);
            z_offset = Integer.parseInt(args[4]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cThe entered offsets are not numbers!");
            return;
        }

        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
            player.sendMessage("§cYou do not have a WorldEdit session!");
            return;
        }

        IDungeonGenerator generator = level.getGenerator();
        Region region;
        BlockVector3 dist;
        try {
            region = session.getRegionSelector(session.getSelectionWorld()).getRegion();
            dist = region.getMaximumPoint().subtract(region.getMinimumPoint()).add(1 + x_offset, 1, 1 + z_offset);
            if (dist.getBlockY() != generator.getRoomHeight() ||
                    dist.getBlockZ() % (generator.getRoomSize() + z_offset) != 0 ||
                    dist.getBlockX() % (generator.getRoomSize() + x_offset) != 0) {
                player.sendMessage("§cThe room selection size must be " + generator.getRoomSize() + "x" + generator.getRoomHeight() + "x" + generator.getRoomSize() + " !");
                return;
            }
        } catch (Exception e) {
            player.sendMessage("§cAn error has occured while obtaining the selection:");
            player.sendMessage("§c" + e.getMessage());
            return;
        }

        int xRooms = dist.getBlockX() / (generator.getRoomSize() + x_offset);
        int zRooms = dist.getBlockZ() / (generator.getRoomSize() + z_offset);
        int moveSide = xRooms == types.length ? 1 : zRooms == types.length ? 2 : 0;

        if (moveSide == 0) {
            player.sendMessage("§cThe number of rooms does not correspond to the number of room types!");
            return;
        }

        BlockVector3 min = region.getMinimumPoint();
        for (int x = 0; x < dist.getBlockX(); x += generator.getRoomSize() + x_offset) {
            for (int z = 0; z < dist.getBlockZ(); z += generator.getRoomSize() + z_offset) {
                int typeIndex = moveSide == 1 ? x / (generator.getRoomSize() + x_offset) : z / (generator.getRoomSize() + z_offset);
                int roomIndex = moveSide == 1 ? z / (generator.getRoomSize() + z_offset) : x / (generator.getRoomSize() + x_offset);
                RoomType type = types[typeIndex];
                Location minPos = new Location(player.getWorld(),
                        min.getBlockX() + x, min.getBlockY(), min.getBlockZ() + z);
                String name = "room_" + type.name().toLowerCase() + "_" + Math.abs(roomIndex);
                Vector3i size = new Vector3i(generator.getRoomSize(), generator.getRoomHeight(), generator.getRoomSize());

                new Room(size, groupName, name, minPos, type);
            }
        }

        player.sendMessage("§aThe rooms have been created!");
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0)
            return null;

        Collection<String> possibilities = switch (args.length) {
            case 1 -> {
                YamlConfiguration config = Configs.getConfig("levels");
                assert config != null;
                yield config.getKeys(false);
            }
            case 2 -> {
                File[] files = GameUtil.listChildFiles("rooms");
                if (files == null)
                    yield null;

                Set<String> rooms = new HashSet<>();
                for (File file: files) {
                    rooms.add(file.getName().replace(".yml", ""));
                }
                yield rooms;
            }
            case 3 -> {
                ArrayList<String> completions = new ArrayList<>();

                for (RoomType roomType: RoomType.values()) {
                    completions.add(roomType.name());
                }
                completions.add("ALL");
                yield completions;
            }
            default -> null;
        };
        if (possibilities == null)
            return new ArrayList<>();

        return GameUtil.getCommandCompletions(args[args.length - 1], possibilities);
    }
}
