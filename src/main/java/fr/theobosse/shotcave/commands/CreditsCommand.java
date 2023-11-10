package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.api.manager.EntityManager;
import fr.theobosse.shotcave.api.objects.entities.IGameLivingEntity;
import fr.theobosse.shotcave.tools.GameUtil;
import fr.theobosse.shotcave.translation.Text;
import org.bukkit.Particle;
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

public class CreditsCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        sendCredits(player, args);
        return true;
    }

    private void sendCredits(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(" ");
            player.sendMessage(Text.get("credits.title"));
            player.sendMessage(" ");
            player.sendMessage(Text.get("credits.authors"));
            player.sendMessage(Text.get("credits.artists.title") + Text.get("credits.artists.list"));
            player.sendMessage(Text.get("credits.thanks.title") + Text.get("credits.thanks.list"));
            player.sendMessage(Text.get("credits.playtesters.title") + Text.get("credits.playtesters.list"));
            player.sendMessage(Text.get("credits.open-source.title") + Text.get("credits.open-source.list"));
        } else if (args[0].equals("opensource")) {
            player.sendMessage(" ");
            player.sendMessage(Text.get("licences.title"));
            player.sendMessage(" ");
            player.sendMessage("§l§6" + Text.get("licences.deanveloper.libraries"));
            player.sendMessage("§7" + Text.get("licences.deanveloper.contents"));
            player.sendMessage(" ");
            player.sendMessage("§l§6" + Text.get("licences.SkytAsul.libraries"));
            player.sendMessage("§7" + Text.get("licences.SkytAsul.contents"));
        }
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return GameUtil.getCommandCompletions(args[0], "opensource");
        }
        return null;
    }
}
