package fr.theobosse.roguelike.commands;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.Room;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RoomCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cCommand must be run from a player!");
            return true;
        }

        if (args.length < 3 || args.length > 4) {
            sender.sendMessage("§cFormat: /room <dungeon> <room_type> <room_name> or /room <dungeon> ALL <x_offset> <z_offset>");
            return true;
        }

        Level level = Level.getLevel(args[0]);
        if (level == null) {
            sender.sendMessage("§cThe entered dungeon was not found!");
            return true;
        }

        if (args.length == 3)
            saveRoom(player, level, args);
        else saveAllRooms(player, level, args);
        return true;
    }

    public void saveRoom(Player player, Level level, String[] args) {
        Room.RoomType type;
        try {
            type = Room.RoomType.valueOf(args[1].toUpperCase());
        } catch (IllegalArgumentException e) {
            player.sendMessage("§cThe entered room type was not found."); // Le type de salle entré n'a pas été trouvé
            return;
        }

        String roomName = args[2];

        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
            player.sendMessage("§cYou do not have a WorldEdit session. Please select an area.");
            return;
        }

        try {
            Region region = session.getRegionSelector(session.getSelectionWorld()).getRegion();
            BlockVector3 dist = region.getMaximumPoint().subtract(region.getMinimumPoint()).add(1, 1, 1);
            if (dist.getBlockX() != level.getRoomSize() || dist.getBlockY() != level.getRoomHeight() || dist.getBlockZ() != level.getRoomSize()) {
                player.sendMessage("§cThe selection size must be " + level.getRoomSize() + "x" + level.getRoomHeight() + "x" + level.getRoomSize() + "!");
                player.sendMessage("§cYou have selected a size of " + dist.getBlockX() + "x" + dist.getBlockY() + "x" + dist.getBlockZ() + "!");
                return;
            }

            Location minPos = new Location(player.getWorld(),
                    region.getMinimumPoint().getBlockX(),
                    region.getMinimumPoint().getBlockY(),
                    region.getMinimumPoint().getBlockZ());

            new Room(level, roomName, minPos, type);
            player.sendMessage("§aThe room was created!");
        } catch (IncompleteRegionException e) {
//            player.sendMessage("§cUne erreur est survenue lors de la récupération de la sélection !");
            player.sendMessage("§cAn error has occured while obtaining the selection:");
            player.sendMessage("§c" + e.getMessage());
        }
    }

    private void saveAllRooms(Player player, Level level, String[] args) {
        if (!args[1].equalsIgnoreCase("ALL")) {
//            player.sendMessage("§cLe type de salle entré n'est pas ALL !");
            player.sendMessage("§cThe entered room type is not ALL!");
            return;
        }

        Room.RoomType[] types = {Room.RoomType.OPEN_SPACE, Room.RoomType.ONE_WALL, Room.RoomType.CORNER, Room.RoomType.TUNNEL, Room.RoomType.DEAD_END};

        int x_offset;
        int z_offset;

        try {
            x_offset = Integer.parseInt(args[2]);
            z_offset = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cThe entered offsets are not numbers!");
//            player.sendMessage("§cLes offsets entrés ne sont pas des nombres !");
            return;
        }

        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
//            player.sendMessage("§cVous n'avez pas de session WorldEdit !");
            player.sendMessage("§cYou do not have a WorldEdit session!");
            return;
        }

        Region region;
        BlockVector3 dist;
        try {
            region = session.getRegionSelector(session.getSelectionWorld()).getRegion();
            dist = region.getMaximumPoint().subtract(region.getMinimumPoint()).add(1 + x_offset, 1, 1 + z_offset);
            if (dist.getBlockY() != level.getRoomHeight() ||
                    dist.getBlockZ() % (level.getRoomSize() + z_offset) != 0 ||
                    dist.getBlockX() % (level.getRoomSize() + x_offset) != 0) {
//                player.sendMessage("§cChaque sélection de salle doit faire du " + level.getRoomSize() + "x" + level.getRoomHeight() + "x" + level.getRoomSize() + " !");
                player.sendMessage("§cThe room selection size must be " + level.getRoomSize() + "x" + level.getRoomHeight() + "x" + level.getRoomSize() + " !");
                return;
            }
        } catch (IncompleteRegionException e) {
//            player.sendMessage("§cUne erreur est survenue lors de la récupération de la sélection !");
            player.sendMessage("§cAn error has occured while obtaining the selection:");
            player.sendMessage("§c" + e.getMessage());
            return;
        }

        int xRooms = dist.getBlockX() / (level.getRoomSize() + x_offset);
        int zRooms = dist.getBlockZ() / (level.getRoomSize() + z_offset);
        int moveSide = xRooms == types.length ? 1 : zRooms == types.length ? 2 : 0;

        if (moveSide == 0) {
//            player.sendMessage("§cLe nombre de salles ne correspond pas au nombre de types de salles !");
            player.sendMessage("§cThe number of rooms does not correspond to the number of room types!");
            return;
        }

        BlockVector3 min = region.getMinimumPoint();
        for (int x = 0; x < dist.getBlockX(); x += level.getRoomSize() + x_offset) {
            for (int z = 0; z < dist.getBlockZ(); z += level.getRoomSize() + z_offset) {
                int typeIndex = moveSide == 1 ? x / (level.getRoomSize() + x_offset) : z / (level.getRoomSize() + z_offset);
                int roomIndex = moveSide == 1 ? z / (level.getRoomSize() + z_offset) : x / (level.getRoomSize() + x_offset);
                Room.RoomType type = types[typeIndex];
                Location minPos = new Location(player.getWorld(),
                        min.getBlockX() + x, min.getBlockY(), min.getBlockZ() + z);
                String name = "room_" + type.name().toLowerCase() + "_" + Math.abs(roomIndex);
                new Room(level, name, minPos, type);
            }
        }

//        player.sendMessage("§aLes salles ont été créées !");
        player.sendMessage("§aThe rooms have been created!");
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            YamlConfiguration config = Configs.getConfig("levels");
            assert config != null;
            ArrayList<String> possibilities = new ArrayList<>(config.getKeys(false));
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], possibilities, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
