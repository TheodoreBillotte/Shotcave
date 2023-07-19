package fr.theobosse.roguelike.commands;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import fr.theobosse.roguelike.generation.Level;
import fr.theobosse.roguelike.generation.Room;
import fr.theobosse.roguelike.generation.DungeonGenerator;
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
        
        if (args.length != 3) {
            sender.sendMessage("§cFormat: /room <donjon> <room_type> <nom de salle>");
            return true;
        }

        Level level = Level.getLevel(args[0]);
        if (level == null) {
            sender.sendMessage("§cLe donjon entré n'a pas été trouvé !");
            return true;
        }

        Room.RoomType type;
        try {
            type = Room.RoomType.valueOf(args[1].toUpperCase());
        } catch (IllegalArgumentException e) {
            sender.sendMessage("§cLe type de salle entré n'a pas été trouvé !");
            return true;
        }

        DungeonGenerator dungeon = level.getGenerator();
        String roomName = args[2];

        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
            sender.sendMessage("§cVous n'avez pas de session WorldEdit !");
            return true;
        }
        try {
            Region region = session.getRegionSelector(session.getSelectionWorld()).getRegion();
            BlockVector3 dist = region.getMaximumPoint().subtract(region.getMinimumPoint()).add(1, 1, 1);
            if (dist.getBlockX() != dungeon.getRoomSize() || dist.getBlockY() != dungeon.getRoomHeight() || dist.getBlockZ() != dungeon.getRoomSize()) {
                sender.sendMessage("§cLa sélection doit faire " + dungeon.getRoomSize() + "x" + dungeon.getRoomHeight() + "x" + dungeon.getRoomSize() + " !");
                sender.sendMessage("§cVous avez sélectionné une zone de " + dist.getBlockX() + "x" + dist.getBlockY() + "x" + dist.getBlockZ() + " !");
                return true;
            }

            new Room(level, roomName, region, type);
            sender.sendMessage("§aLa salle a été créée !");
        } catch (IncompleteRegionException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

}
