package fr.theobosse.roguelike.commands;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import fr.theobosse.roguelike.game.level.Level;
import fr.theobosse.roguelike.generation.DungeonGenerator;
import org.bukkit.block.Block;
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
        
        if (args.length != 2) {
            sender.sendMessage("§cFormat: /room <donjon> <nom de salle>");
            return true;
        }

        Level level = Level.getLevel(args[0]);
        if (level == null) {
            sender.sendMessage("§cLe donjon entré n'a pas été trouvé !");
            return true;
        }

        DungeonGenerator dungeon = level.getGenerator();
        String roomName = args[1];

        WorldEdit worldEdit = WorldEdit.getInstance();
        LocalSession session = worldEdit.getSessionManager().findByName(player.getName());
        if (session == null) {
            sender.sendMessage("§cVous n'avez pas de session WorldEdit !");
            return true;
        }
        try {
            Region region = session.getRegionSelector(session.getSelectionWorld()).getRegion();
            BlockVector3 dist = region.getMaximumPoint().subtract(region.getMinimumPoint());
            if (dist.getBlockX() != dungeon.getRoomSize() || dist.getBlockY() != dungeon.getRoomHeight() || dist.getBlockZ() != dungeon.getRoomSize()) {
                sender.sendMessage("§cLa sélection doit faire " + dungeon.getRoomSize() + "x" + dungeon.getRoomHeight() + "x" + dungeon.getRoomSize() + " !");
                return true;
            }
            region.iterator().forEachRemaining(blockVector3 -> {
                Block block = player.getWorld().getBlockAt(blockVector3.getBlockX(), blockVector3.getBlockY(), blockVector3.getBlockZ());
                String bd = block.getBlockData().getAsString(true);
//                BlockData data = Bukkit.createBlockData(bd);
            });
        } catch (IncompleteRegionException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

}
