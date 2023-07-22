package fr.theobosse.roguelike.commands;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.Room;
import fr.theobosse.roguelike.generation.DungeonGenerator;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class RoomCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cVous ne pouvez pas faire ça avec la console !");
            return true;
        }
        
        if (args.length < 3 || args.length > 4) {
            sender.sendMessage("§cFormat: /room <donjon> <room_type> <nom de salle> ou /room <donjon> ALL <x_offset> <z_offset>");
            return true;
        }

        Level level = Level.getLevel(args[0]);
        if (level == null) {
            sender.sendMessage("§cLe donjon entré n'a pas été trouvé !");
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
            player.sendMessage("§cLe type de salle entré n'a pas été trouvé !");
            return;
        }

        DungeonGenerator dungeon = level.getGenerator();
        String roomName = args[2];

        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
            player.sendMessage("§cVous n'avez pas de session WorldEdit !");
            return;
        }

        try {
            Region region = session.getRegionSelector(session.getSelectionWorld()).getRegion();
            BlockVector3 dist = region.getMaximumPoint().subtract(region.getMinimumPoint()).add(1, 1, 1);
            if (dist.getBlockX() != level.getRoomSize() || dist.getBlockY() != level.getRoomHeight() || dist.getBlockZ() != level.getRoomSize()) {
                player.sendMessage("§cLa sélection doit faire " + level.getRoomSize() + "x" + level.getRoomHeight() + "x" + level.getRoomSize() + " !");
                player.sendMessage("§cVous avez sélectionné une zone de " + dist.getBlockX() + "x" + dist.getBlockY() + "x" + dist.getBlockZ() + " !");
                return;
            }

            Location minPos = new Location(player.getWorld(),
                    region.getMinimumPoint().getBlockX(),
                    region.getMinimumPoint().getBlockY(),
                    region.getMinimumPoint().getBlockZ());

            new Room(level, roomName, minPos, type);
            player.sendMessage("§aLa salle a été créée !");
        } catch (IncompleteRegionException e) {
            player.sendMessage("§cUne erreur est survenue lors de la récupération de la sélection !");
            player.sendMessage("§c" + e.getMessage());
        }
    }

    private void saveAllRooms(Player player, Level level, String[] args) {
        if (!args[1].equalsIgnoreCase("ALL")) {
            player.sendMessage("§cLe type de salle entré n'est pas ALL !");
            return;
        }

        Room.RoomType[] types = {Room.RoomType.OPEN_SPACE, Room.RoomType.ONE_WALL, Room.RoomType.CORNER, Room.RoomType.TUNNEL, Room.RoomType.DEAD_END};

        int x_offset;
        int z_offset;

        try {
            x_offset = Integer.parseInt(args[2]);
            z_offset = Integer.parseInt(args[3]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cLes offsets entrés ne sont pas des nombres !");
            return;
        }

        DungeonGenerator dungeon = level.getGenerator();

        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
            player.sendMessage("§cVous n'avez pas de session WorldEdit !");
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
                player.sendMessage("§cChaque sélection de salle doit faire du " + level.getRoomSize() + "x" + level.getRoomHeight() + "x" + level.getRoomSize() + " !");
                return;
            }
        } catch (IncompleteRegionException e) {
            player.sendMessage("§cUne erreur est survenue lors de la récupération de la sélection !");
            player.sendMessage("§c" + e.getMessage());
            return;
        }

        int xRooms = dist.getBlockX() / (level.getRoomSize() + x_offset);
        int zRooms = dist.getBlockZ() / (level.getRoomSize() + z_offset);
        int moveSide = xRooms == types.length ? 1 : zRooms == types.length ? 2 : 0;

        if (moveSide == 0) {
            player.sendMessage("§cLe nombre de salles ne correspond pas au nombre de types de salles !");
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

        player.sendMessage("§aLes salles ont été créées !");
    }

}
