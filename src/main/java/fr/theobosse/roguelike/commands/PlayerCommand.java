package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.game.GamePlayer;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.tools.DataManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerCommand implements CommandExecutor, TabCompleter {
  @Override
  public boolean onCommand(@NotNull CommandSender commandSender,
                           @NotNull Command command, @NotNull String cmd,
                           @NotNull String[] args) {
    if (!(commandSender instanceof Player player)) {
      commandSender.sendMessage("§cCommand must run by a player!");
      return false;
    }

    if (args.length < 1) {
      player.sendMessage(
          "§cInvalid number of arguments. Type /help player for help");
      return false;
    }
    switch (args[0]) {
            case "reset" -> {
                if (args.length == 1) {
                    (new GamePlayer(player, null)).reset(); // this is ugly
                    return true;
                }
                if (args.length == 2) {
                    Player p = Bukkit.getPlayer(args[1]);
                    if (p == null) {
                        player.sendMessage("§cInvalid player. Usage: /player <reset> [player]");
                    }
                    (new GamePlayer(player, null)).reset(); // this is ugly
                }
            }
            case "info" -> {
                GamePlayer gamePlayer = GameManager.getGamePlayer(player);
                if (gamePlayer == null) {
                    player.sendMessage("§cYou are not in a game!");
                    return false;
                }
                player.sendMessage("game: " + gamePlayer.getGame().getHost().getName());
                player.sendMessage("is ghost: " + gamePlayer.isGhost());
                player.sendMessage("state: " + gamePlayer.getState());
            }
            case "revive" -> {
                GamePlayer target = null;
                if (args.length == 1) {
                    target = GameManager.getGamePlayer(player);
                    if (target == null)
                        target = (new GamePlayer(player, null)); // this is ugly
                }
                if (args.length == 2) {
                    Player p = Bukkit.getPlayer(args[1]);
                    if (p == null) {
                        player.sendMessage("§cInvalid player. Usage: /player <reset> [player]");
                    } else {
                        GamePlayer gp = GameManager.getGamePlayer(p);
                        target = new GamePlayer(player, null); // this is ugly
                    }
                }
                if (target != null)
                    target.reset();
                else
                    player.sendMessage("§cInvalid target.");
            }
        }

        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {

            ArrayList<String> completions = new ArrayList<>();
            ArrayList<String> options = new ArrayList<>();
            options.add("reset");
            options.add("info");

            StringUtil.copyPartialMatches(args[0], options, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
