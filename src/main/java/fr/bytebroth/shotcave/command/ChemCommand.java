package fr.bytebroth.shotcave.command;

import fr.bytebroth.shotcave.api.object.entity.IGameLivingEntity;
import fr.bytebroth.shotcave.manager.GameManager;
import fr.bytebroth.shotcave.translation.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChemCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        for (Entity nearbyEnt: player.getNearbyEntities(10, 10, 10)) {
            if (!(nearbyEnt instanceof LivingEntity livingEntity))
                continue;
            IGameLivingEntity gameLivingEntity = GameManager.getGameLivingEntityStatic(livingEntity);
            if (gameLivingEntity == null)
                continue;

        }

        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        return null;
    }
}
